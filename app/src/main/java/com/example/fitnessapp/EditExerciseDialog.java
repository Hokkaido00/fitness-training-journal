package com.example.fitnessapp;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.fitnessapp.model.UserExercise;
import com.google.android.material.textfield.TextInputEditText;

public class EditExerciseDialog {

    public interface OnSaveListener {
        void onSave(UserExercise updatedExercise);
    }

    public static void show(Context context, UserExercise exercise, OnSaveListener listener) {
        // 🔹 Создаём AlertDialog с прозрачным фоном
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.DialogThemeBlue);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_edit_exercise, null);
        builder.setView(view);

        AlertDialog dialog = builder.create();

        // 🔹 Делаем фон диалога прозрачным (чтобы видеть наши скругления)
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        // 🔹 Привязка View (поддерживаем и EditText, и TextInputEditText)
        EditText etSets = findEditText(view, R.id.etSets);
        EditText etReps = findEditText(view, R.id.etReps);
        EditText etWeight = findEditText(view, R.id.etWeight);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        // 🔹 Заполнение текущими значениями (безопасно, с проверкой на null)
        if (exercise.getSets() != null) {
            etSets.setText(String.valueOf(exercise.getSets()));
        }
        if (exercise.getReps() != null) {
            etReps.setText(String.valueOf(exercise.getReps()));
        }
        if (exercise.getWeightKg() != null) {
            etWeight.setText(String.valueOf(exercise.getWeightKg()));
        }

        // 🔹 Кнопка: Отмена
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        // 🔹 Кнопка: Сохранить (твоя логика + улучшения)
        btnSave.setOnClickListener(v -> {
            try {
                // Парсинг с обработкой пустых значений
                String setsStr = etSets.getText().toString().trim();
                String repsStr = etReps.getText().toString().trim();
                String weightStr = etWeight.getText().toString().trim();

                if (setsStr.isEmpty() || repsStr.isEmpty()) {
                    Toast.makeText(context, "Подходы и повторения обязательны", Toast.LENGTH_SHORT).show();
                    return;
                }

                int sets = Integer.parseInt(setsStr);
                int reps = Integer.parseInt(repsStr);
                Double weight = weightStr.isEmpty() ? null : Double.parseDouble(weightStr);

                // 🔹 Обновляем объект (твоя логика)
                exercise.setSets(sets);
                exercise.setReps(reps);
                exercise.setWeightKg(weight);

                // 🔹 Вызываем коллбек
                listener.onSave(exercise);

                dialog.dismiss();
                Toast.makeText(context, "Упражнение обновлено ✓", Toast.LENGTH_SHORT).show();

            } catch (NumberFormatException e) {
                Toast.makeText(context, "Введите корректные числа", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    // 🔹 Универсальный метод: находит EditText или TextInputEditText
    private static EditText findEditText(View root, int id) {
        View view = root.findViewById(id);
        if (view instanceof EditText) {
            return (EditText) view;
        }
        return null;
    }
}