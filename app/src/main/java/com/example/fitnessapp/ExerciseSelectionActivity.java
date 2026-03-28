package com.example.fitnessapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitnessapp.model.ExerciseTemplate;
import com.example.fitnessapp.model.UserExercise;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ExerciseSelectionActivity extends AppCompatActivity {

    private static final String TAG = "ExerciseSelection";

    private long userId;
    private List<ExerciseTemplate> allTemplates;
    private List<ExerciseTemplate> filteredTemplates;
    private ExerciseSelectionAdapter adapter;
    private TextInputEditText editTextSearch;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercise_selection);

        // 1. Получаем userId из Intent
        userId = getIntent().getLongExtra("userId", 0);
        Log.d(TAG, "👤 userId в ExerciseSelection: " + userId);

        // 🔥 Проверка: если userId невалиден — завершаем активность
        if (userId <= 0) {
            Log.e(TAG, "❌ userId невалиден! Завершаю активность");
            Toast.makeText(this, "Ошибка авторизации", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 2. Инициализация UI
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        editTextSearch = findViewById(R.id.editTextSearch);

        // 3. Настройка Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        // 4. Загрузка списка упражнений с сервера
        apiService.getAllExercises().enqueue(new Callback<List<ExerciseTemplate>>() {
            @Override
            public void onResponse(Call<List<ExerciseTemplate>> call, Response<List<ExerciseTemplate>> response) {
                Log.d(TAG, "📡 Код ответа: " + response.code() + ", Успех: " + response.isSuccessful());

                if (response.isSuccessful() && response.body() != null) {
                    List<ExerciseTemplate> body = response.body();
                    Log.d(TAG, "✅ Загружено упражнений: " + body.size());

                    // Логируем первые 3 записи для отладки
                    for (int i = 0; i < Math.min(3, body.size()); i++) {
                        ExerciseTemplate t = body.get(i);
                        Log.d(TAG, "   #" + i + ": id=" + t.getId() + ", name='" + t.getName() + "'");
                    }

                    if (body.isEmpty()) {
                        Log.w(TAG, "⚠️ Сервер вернул ПУСТОЙ список!");
                        Toast.makeText(ExerciseSelectionActivity.this, "Нет упражнений на сервере", Toast.LENGTH_LONG).show();
                        return;
                    }

                    allTemplates = new ArrayList<>(body);
                    filteredTemplates = new ArrayList<>(allTemplates);

                    // 5. Создаём адаптер с обработчиком клика
                    adapter = new ExerciseSelectionAdapter(filteredTemplates, item -> {
                        Log.d(TAG, "🎯 Выбрано: " + item.getName() + ", ID: " + item.getId());

                        // Создаём UserExercise для отправки на сервер
                        UserExercise userExercise = new UserExercise(
                                null,                           // id (null — создаст сервер)
                                userId,                         // userId текущего пользователя
                                item.getId(),                   // ID шаблона упражнения
                                item.getName(),                 // название
                                item.getDescription(),          // описание
                                item.getCategory(),             // категория
                                item.getDefaultSets(),          // подходы по умолчанию
                                item.getDefaultReps(),          // повторения по умолчанию
                                null                            // createdAt (заполнит сервер)
                        );

                        Log.d(TAG, "📦 Отправляю на сервер: userId=" + userId + ", templateId=" + item.getId());

                        // 🔥 ОТПРАВЛЯЕМ НА СЕРВЕР
                        apiService.addUserExercise(userExercise).enqueue(new Callback<UserExercise>() {
                            @Override
                            public void onResponse(Call<UserExercise> call, Response<UserExercise> response) {
                                Log.d(TAG, "📡 Ответ сервера: " + response.code() + ", успешен: " + response.isSuccessful());

                                if (response.isSuccessful() && response.body() != null) {
                                    Log.d(TAG, "✅ Упражнение сохранено! ID на сервере: " + response.body().getId());

                                    // 🔥 Сообщаем родительской активности об успехе
                                    setResult(RESULT_OK);
                                    finish(); // Закрываем экран выбора
                                } else {
                                    Log.e(TAG, "❌ Ошибка сохранения: " + response.code());
                                    try {
                                        if (response.errorBody() != null) {
                                            Log.e(TAG, "📄 Тело ошибки: " + response.errorBody().string());
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    Toast.makeText(ExerciseSelectionActivity.this,
                                            "Не удалось добавить: " + response.code(), Toast.LENGTH_LONG).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<UserExercise> call, Throwable t) {
                                Log.e(TAG, "💥 Network error: " + t.getMessage(), t);
                                Toast.makeText(ExerciseSelectionActivity.this,
                                        "Нет связи: " + t.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
                    });

                    Log.d(TAG, "✅ Адаптер создан, устанавливаю в RecyclerView");
                    recyclerView.setAdapter(adapter);

                } else {
                    Log.e(TAG, "❌ Ошибка ответа: " + response.code());
                    try {
                        if (response.errorBody() != null) {
                            Log.e(TAG, "📄 Тело ошибки: " + response.errorBody().string());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    Toast.makeText(ExerciseSelectionActivity.this, "Ошибка: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ExerciseTemplate>> call, Throwable t) {
                Log.e(TAG, "💥 Network failure: " + t.getMessage(), t);
                Toast.makeText(ExerciseSelectionActivity.this,
                        "Нет связи: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        // 6. Обработчик поиска
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // 🔹 Метод фильтрации списка по поисковому запросу
    private void filter(String query) {
        if (adapter == null) return;

        filteredTemplates.clear();
        if (query.isEmpty()) {
            filteredTemplates.addAll(allTemplates);
        } else {
            String lowerQuery = query.toLowerCase();
            for (ExerciseTemplate template : allTemplates) {
                if (template.getName().toLowerCase().contains(lowerQuery) ||
                        template.getDescription().toLowerCase().contains(lowerQuery) ||
                        template.getCategory().toLowerCase().contains(lowerQuery)) {
                    filteredTemplates.add(template);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }
}