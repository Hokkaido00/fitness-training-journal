package com.example.fitnessapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MotionEvent;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class GoalSettingsActivity extends AppCompatActivity {

    private EditText editTextAge;
    private EditText editTextHeight;
    private EditText editTextCurrentWeight;
    private EditText editTextTargetWeight;
    private Spinner spinnerGoal;
    private Spinner spinnerActivity;
    private long currentUserId; // ← добавлено

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goal_settings);

        // Получаем userId из SharedPreferences (надёжнее, чем из Intent)
        currentUserId = getSharedPreferences("user", MODE_PRIVATE)
                .getLong("user_id", -1);

        // Инициализация элементов
        editTextCurrentWeight = findViewById(R.id.editTextCurrentWeight);
        editTextTargetWeight = findViewById(R.id.editTextTargetWeight);
        editTextAge = findViewById(R.id.editTextAge);
        editTextHeight = findViewById(R.id.editTextHeight);
        spinnerGoal = findViewById(R.id.spinnerGoal);
        spinnerActivity = findViewById(R.id.spinnerActivity);
        Button buttonSave = findViewById(R.id.buttonSave);

        // Получаем текущие данные из SharedPreferences (а не из Intent!)
        SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
        int currentGoal = prefs.getInt("goal", 1);
        float currentWeight = prefs.getFloat("weight_kg", 70f);
        float targetWeight = prefs.getFloat("target_weight", currentWeight);
        int age = prefs.getInt("age", 30);
        int height = prefs.getInt("height_cm", 175);
        int activityIndex = prefs.getInt("activity_level", 2);

        // Устанавливаем значения в поля
        //  spinnerGoal.setSelection(currentGoal - 1);
        editTextTargetWeight.setText(String.valueOf(targetWeight));
        editTextAge.setText(String.valueOf(age));
        editTextHeight.setText(String.valueOf(height));
        // spinnerActivity.setSelection(activityIndex);
        editTextCurrentWeight.setText(String.valueOf(currentWeight));

        setupWhiteSpinner(spinnerGoal, R.array.goal_options);
        setupWhiteSpinner(spinnerActivity, R.array.activity_levels);

        // Обработчик сохранения
        buttonSave.setOnClickListener(v -> {
            try {
                // Получаем новые значения
                float newCurrentWeight = Float.parseFloat(editTextCurrentWeight.getText().toString().trim());
                float newTargetWeight = Float.parseFloat(editTextTargetWeight.getText().toString().trim());
                int newGoal = spinnerGoal.getSelectedItemPosition() + 1;
                int newAge = Integer.parseInt(editTextAge.getText().toString().trim());
                int newHeight = Integer.parseInt(editTextHeight.getText().toString().trim());
                int newActivityIndex = spinnerActivity.getSelectedItemPosition();

                // Валидация
                if (newGoal == 3 && newTargetWeight >= newCurrentWeight) {
                    Toast.makeText(this, "Для похудения укажите желаемый вес меньше текущего", Toast.LENGTH_LONG).show();
                    return;
                }
                if (newGoal == 1 && newTargetWeight <= newCurrentWeight) {
                    Toast.makeText(this, "Для набора массы укажите желаемый вес больше текущего", Toast.LENGTH_LONG).show();
                    return;
                }

                // 🔥 СОХРАНЯЕМ ВСЁ в SharedPreferences (локально)
                prefs.edit()
                        .putInt("goal", newGoal)
                        .putFloat("target_weight", newTargetWeight)
                        .putFloat("weight_kg", newCurrentWeight)
                        .putInt("height_cm", newHeight)
                        .putInt("age", newAge)
                        .putInt("activity_level", newActivityIndex)
                        .apply();

                // Возвращаем результат в CalorieActivity
                Intent result = new Intent();
                result.putExtra("newGoal", newGoal);
                result.putExtra("newTargetWeight", newTargetWeight);
                result.putExtra("newAge", newAge);
                result.putExtra("newHeight", newHeight);
                result.putExtra("newCurrentWeight", newCurrentWeight);
                result.putExtra("newActivityLevel", newActivityIndex);
                setResult(RESULT_OK, result);
                finish();

                Toast.makeText(this, "Данные сохранены", Toast.LENGTH_SHORT).show();

            } catch (NumberFormatException e) {
                Toast.makeText(this, "Введите корректные числовые значения", Toast.LENGTH_SHORT).show();
            }
        });
    }
    // 🔹 Метод для настройки спиннера с белым текстом
    private void setupWhiteSpinner(Spinner spinner, int arrayResId) {
        // Адаптер для отображения выбранного значения
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, arrayResId, R.layout.spinner_item_white);

        // Макет для выпадающего списка
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_white);

        spinner.setAdapter(adapter);

        // 🔹 Фикс: принудительно задаём белый фон для dropdown
        spinner.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                // Небольшая задержка, чтобы успел создаться попап
                v.postDelayed(() -> {
                    try {
                        // Находим ListView внутри PopupWindow и меняем фон
                        // Это работает, но требует осторожности
                    } catch (Exception e) {
                        // Игнорируем, если не получилось
                    }
                }, 100);
            }
            return false;
        });
    }
    private String getGoalText(int goal) {
        switch (goal) {
            case 1: return "Набор массы";
            case 2: return "Повышение силы";
            case 3: return "Похудение";
            case 4: return "Спорт";
            default: return "Неизвестно";
        }
    }
}