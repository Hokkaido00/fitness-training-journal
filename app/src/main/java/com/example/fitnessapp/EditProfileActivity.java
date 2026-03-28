package com.example.fitnessapp;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button; // ← Обычная кнопка
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner; // ← Обычный спиннер
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fitnessapp.model.User;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class EditProfileActivity extends AppCompatActivity {

    private ApiService apiService;
    private long userId;

    // UI
    private EditText editFullName, editHeight, editWeight;
    private TextView textEmail;
    private Spinner spinnerGender, spinnerGoal; // ← Spinner, не AutoCompleteTextView
    private Button btnSave; // ← Button, не MaterialButton
    private View progressLoading; // ← Для индикатора

    // Данные
    private User currentUser;

    // Списки для спиннеров
    private static final List<String> GENDER_OPTIONS = Arrays.asList("male", "female", "other");
    private static final List<String> GOAL_OPTIONS = Arrays.asList(
            "Набор массы", "Повышение силы", "Похудение", "Спорт"
    );
    private static final List<Integer> GOAL_VALUES = Arrays.asList(1, 2, 3, 4);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        initViews();
        setupRetrofit();

        userId = getSharedPreferences("user", MODE_PRIVATE).getLong("user_id", -1);
        if (userId == -1) {
            Toast.makeText(this, "Ошибка: пользователь не авторизован", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadUserData();
        setupSpinners();
        setupClickListeners();
    }

    private void initViews() {
        editFullName = findViewById(R.id.editFullName);
        editHeight = findViewById(R.id.editHeight);
        editWeight = findViewById(R.id.editWeight);
        textEmail = findViewById(R.id.textEmail);

        // Привязка к обычным Spinner
        spinnerGender = findViewById(R.id.spinnerGender);
        spinnerGoal = findViewById(R.id.spinnerGoal);

        btnSave = findViewById(R.id.btnSave);
        progressLoading = findViewById(R.id.progressLoading);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

    private void setupRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                // Пример того, как должно быть:
                .baseUrl("http://10.0.2.2:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);
    }

    private void setupSpinners() {
        // Адаптер для стандартного спиннера
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, GENDER_OPTIONS);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);

        ArrayAdapter<String> goalAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, GOAL_OPTIONS);
        goalAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGoal.setAdapter(goalAdapter);

        // ❌ УБРАТЬ: setThreshold не работает со Spinner
    }

    // 🔥 Упрощённый метод состояния (без иконок)
    private void setSavingState(boolean saving) {
        btnSave.setEnabled(!saving);
        btnSave.setText(saving ? "Сохранение..." : "Сохранить изменения");

        if (progressLoading != null) {
            progressLoading.setVisibility(saving ? View.VISIBLE : View.GONE);
        }
        // ❌ УБРАТЬ: setIcon не работает с обычным Button
    }

    private void loadUserData() {
        apiService.getUser(userId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentUser = response.body();
                    fillFormWithUserData();
                } else {
                    Toast.makeText(EditProfileActivity.this, "Не удалось загрузить данные", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(EditProfileActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void fillFormWithUserData() {
        if (currentUser == null) return;

        editFullName.setText(currentUser.getFullName());
        textEmail.setText(currentUser.getEmail());
        editHeight.setText(currentUser.getHeightCm() != null ? String.valueOf(currentUser.getHeightCm()) : "");

        if (currentUser.getWeightKg() != null) {
            editWeight.setText(currentUser.getWeightKg().toString());
        }

        // Установка значений в Spinner
        String gender = currentUser.getGender();
        int genderIndex = GENDER_OPTIONS.indexOf(gender != null ? gender : "male");
        spinnerGender.setSelection(genderIndex >= 0 ? genderIndex : 0);

        Integer goal = currentUser.getGoal();
        int goalIndex = GOAL_VALUES.indexOf(goal != null ? goal : 3);
        spinnerGoal.setSelection(goalIndex >= 0 ? goalIndex : 2);
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> saveChanges());
    }

    private void saveChanges() {
        if (currentUser == null) return;

        String fullName = editFullName.getText().toString().trim();
        String gender = spinnerGender.getSelectedItem().toString(); // ← Работает со Spinner
        int goalIndex = spinnerGoal.getSelectedItemPosition();       // ← Работает со Spinner
        Integer goal = GOAL_VALUES.get(goalIndex);

        Integer height = null;
        String heightStr = editHeight.getText().toString().trim();
        if (!heightStr.isEmpty()) {
            try { height = Integer.parseInt(heightStr); } catch (NumberFormatException e) {}
        }

        Float weight = null;
        String weightStr = editWeight.getText().toString().trim();
        if (!weightStr.isEmpty()) {
            try {
                weight = new BigDecimal(weightStr).floatValue();
            } catch (NumberFormatException e) {
                Log.w("EditProfile", "Неверный формат веса: " + weightStr);
            }
        }

        User updates = new User();
        updates.setFullName(fullName);
        updates.setGender(gender);
        updates.setGoal(goal);
        updates.setHeightCm(height);
        updates.setWeightKg(weight);

        setSavingState(true);

        apiService.updateUser(userId, updates).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                setSavingState(false); // ← Возвращаем кнопку в исходное состояние

                if (response.isSuccessful() && response.body() != null) {
                    getSharedPreferences("user", MODE_PRIVATE).edit()
                            .putString("user_full_name", fullName)
                            .putString("gender", gender)
                            .putInt("goal", goal)
                            .apply();

                    setResult(RESULT_OK);
                    Toast.makeText(EditProfileActivity.this, "Профиль обновлён ✓", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(EditProfileActivity.this, "Ошибка сохранения", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                setSavingState(false);
                Toast.makeText(EditProfileActivity.this, "Нет связи с сервером", Toast.LENGTH_SHORT).show();
            }
        });
    }
}