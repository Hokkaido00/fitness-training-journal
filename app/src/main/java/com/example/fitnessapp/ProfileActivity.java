package com.example.fitnessapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fitnessapp.model.DailyRecord;
import com.example.fitnessapp.model.User;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ProfileActivity extends AppCompatActivity {

    private ApiService apiService; // ← ДОБАВЛЕНО
    private static final int REQUEST_CODE_EDIT_PROFILE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        findViewById(R.id.navStats).setOnClickListener(v -> {
            startActivity(new Intent(this, StatsActivity.class));
        });
        findViewById(R.id.navPlan).setOnClickListener(v -> {
            startActivity(new Intent(this, TrainingPlanActivity.class));
        });

        findViewById(R.id.navSearch).setOnClickListener(v -> {
            startActivity(new Intent(this, CalorieActivity.class));
        });
        TextView textBio = findViewById(R.id.textBio);

        findViewById(R.id.btnEditProfile).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
            startActivityForResult(intent, REQUEST_CODE_EDIT_PROFILE);
        });
        findViewById(R.id.navHome).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
        });

        findViewById(R.id.btnShareProfile).setOnClickListener(v -> {
            // TODO: логика шеринга
            Toast.makeText(this, "Ссылка скопирована!", Toast.LENGTH_SHORT).show();
        });

// Аватар (опционально)
        findViewById(R.id.btnEditAvatar).setOnClickListener(v -> {
            // TODO: выбор изображения
            Toast.makeText(this, "Выберите фото", Toast.LENGTH_SHORT).show();
        });
        setupRetrofit();
        setupWeeklyCalorieChart();

        // 🔥 ЕДИНСТВЕННЫЙ слушатель для btnEditProfile
        findViewById(R.id.btnEditProfile).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
            startActivityForResult(intent, REQUEST_CODE_EDIT_PROFILE);
        });

        // Остальные элементы
        ImageView btnSettings = findViewById(R.id.btnSettings);
        btnSettings.setOnClickListener(v -> {

            PopupMenu popup = new PopupMenu(this, btnSettings, Gravity.END, 0, R.style.PopupMenuDark);
            popup.getMenu().add("Выход");
            for (int i = 0; i < popup.getMenu().size(); i++) {
                MenuItem item = popup.getMenu().getItem(i);
                SpannableString title = new SpannableString(item.getTitle());
                title.setSpan(new ForegroundColorSpan(Color.WHITE), 0, title.length(), 0);
                item.setTitle(title);
            }
            popup.setOnMenuItemClickListener(item -> {
                // Сравниваем по ID или по строке без форматирования
                if (item.getTitle().toString().contains("Выход")) {

                    // ✅ 1. Полностью очищаем все данные пользователя
                    getSharedPreferences("user", MODE_PRIVATE)
                            .edit()
                            .clear()  // ← Удаляем ВСЁ: user_id, email, role, etc.
                            .apply();

                    // ✅ 2. Переходим на SplashActivity (не на Login!)
                    Intent intent = new Intent(ProfileActivity.this, SplashActivity.class);

                    // ✅ 3. Очищаем стек активностей, чтобы нельзя было вернуться назад
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                    startActivity(intent);
                    finish(); // Закрываем ProfileActivity

                    Toast.makeText(this, "👋 Вы вышли из аккаунта", Toast.LENGTH_SHORT).show();
                }
                return true;
            });
            popup.show();
        });

        TextView textName = findViewById(R.id.textName);
        long userId = getSharedPreferences("user", MODE_PRIVATE).getLong("user_id", -1);
        if (userId != -1) {
            loadUserName(userId, textName);
        } else {
            textName.setText("Пользователь");
        }

        // 🔥 ОСТАВИТЬ ТОЛЬКО эти:
        findViewById(R.id.btnShareProfile).setOnClickListener(v -> {});
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_EDIT_PROFILE && resultCode == RESULT_OK) {
            // 🔥 Перезагружаем имя пользователя после редактирования
            TextView textName = findViewById(R.id.textName);
            long userId = getSharedPreferences("user", MODE_PRIVATE).getLong("user_id", -1);
            if (userId != -1) {
                loadUserName(userId, textName);
            }

            // 🔥 Опционально: перезагрузить график, если изменились цели/вес
            setupWeeklyCalorieChart();
        }
    }

    private void loadUserName(long userId, TextView textView) {
        textView.setText("Загрузка...");
        Log.d("ProfileDebug", "🔍 Запрос имени для userId: " + userId);

        apiService.getUser(userId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                Log.d("ProfileDebug", "📡 Код ответа: " + response.code());
                Log.d("ProfileDebug", "📡 Успешно: " + response.isSuccessful());

                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();

                    // 🔥 Логируем ВСЕ поля пользователя для отладки
                    Log.d("ProfileDebug", "👤 User object: " + user.toString());
                    Log.d("ProfileDebug", "👤 fullName: '" + user.getFullName() + "'");
                    Log.d("ProfileDebug", "👤 fullName == null: " + (user.getFullName() == null));
                    Log.d("ProfileDebug", "👤 fullName.isEmpty(): " +
                            (user.getFullName() != null && user.getFullName().trim().isEmpty()));

                    String name = user.getFullName();
                    if (name != null && !name.trim().isEmpty()) {
                        textView.setText(name);
                        Log.d("ProfileDebug", "✅ Имя установлено: " + name);
                    } else {
                        textView.setText("Пользователь");
                        Log.w("ProfileDebug", "⚠️ fullName пустой или null");
                    }
                } else {
                    textView.setText("Пользователь");
                    Log.e("ProfileDebug", "❌ Ошибка ответа: " + response.code() + " " + response.message());
                    // 🔥 Пытаемся прочитать тело ошибки
                    try {
                        if (response.errorBody() != null) {
                            Log.e("ProfileDebug", "📄 Error body: " + response.errorBody().string());
                        }
                    } catch (Exception e) {
                        Log.e("ProfileDebug", "Не удалось прочитать errorBody", e);
                    }
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                textView.setText("Пользователь");
                Log.e("ProfileDebug", "🌐 Network failure", t);
            }
        });
    }
    // 🔥 ДОБАВЛЕН МЕТОД
    private void setupRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                // Пример того, как должно быть:
                .baseUrl("http://10.0.2.2:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);
    }
    // Внутри ProfileActivity, добавь этот класс как вложенный или отдельный файл:

    private static class DayAxisValueFormatter extends com.github.mikephil.charting.formatter.ValueFormatter {
        protected final String[] dayLabels; // ← protected, чтобы подкласс видел
        protected final LocalDate startDate; // ← тоже protected

        public DayAxisValueFormatter(LocalDate startDate) {
            this.startDate = startDate;
            dayLabels = new String[7];
            String[] shortDays = {"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"};

            for (int i = 0; i < 7; i++) {
                LocalDate date = startDate.plusDays(i);
                int dayIndex = date.getDayOfWeek().getValue() - 1; // Пн=0
                dayLabels[i] = shortDays[dayIndex]; // 🔥 Только день, без числа
            }
        }

        @Override
        public String getFormattedValue(float value) {
            int index = (int) value;
            if (index >= 0 && index < 7) {
                return dayLabels[index]; // 🔥 Базовая версия: просто "Пн"
            }
            return "";
        }
    }

    private void setupWeeklyCalorieChart() {
        LineChart chart = findViewById(R.id.chartCalories);

        // 🔥 НЕ отключаем оси здесь — всё настроим в drawCalorieChart
        chart.getDescription().setEnabled(false);
        chart.setTouchEnabled(false);
        chart.setDragEnabled(false);
        chart.setScaleEnabled(false);
        chart.setDrawGridBackground(false);

        long userId = getSharedPreferences("user", MODE_PRIVATE)
                .getLong("user_id", -1);

        if (userId == -1) {
            drawEmptyChart(chart);
            return;
        }

        apiService.getLast7Days(userId).enqueue(new Callback<List<DailyRecord>>() {
            @Override
            public void onResponse(Call<List<DailyRecord>> call, Response<List<DailyRecord>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    drawEmptyChart(chart);
                    return;
                }
                drawCalorieChart(chart, response.body());
            }

            @Override
            public void onFailure(Call<List<DailyRecord>> call, Throwable t) {
                drawEmptyChart(chart);
            }
        });
    }

    private void drawCalorieChart(LineChart chart, List<DailyRecord> records) {
        Map<LocalDate, Integer> calorieMap = new HashMap<>();
        for (DailyRecord record : records) {
            try {
                LocalDate date = LocalDate.parse(record.getRecordDate());
                Integer calories = record.getActualCalories();
                calorieMap.put(date, calories != null ? calories : 0);
            } catch (Exception e) {
                Log.e("ProfileActivity", "Ошибка парсинга даты", e);
            }
        }

        LocalDate today = LocalDate.now();
        LocalDate startOfWeek = today.minusDays(today.getDayOfWeek().getValue() - 1);

        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = startOfWeek.plusDays(i);
            int calories = calorieMap.getOrDefault(date, 0);
            entries.add(new Entry(i, calories));
        }

        LineDataSet dataSet = new LineDataSet(entries, "Калории");
        dataSet.setColor(Color.parseColor("#4CAF50"));
        dataSet.setCircleColor(Color.parseColor("#4CAF50"));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setFillColor(Color.parseColor("#4CAF50"));
        dataSet.setFillAlpha(100);
        dataSet.setDrawFilled(true);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineData lineData = new LineData(dataSet);
        chart.setData(lineData);

        // 🔥 НАСТРОЙКА ОСИ X С АНОНИМНЫМ КЛАССОМ
        com.github.mikephil.charting.components.XAxis xAxis = chart.getXAxis();
        xAxis.setEnabled(true);
        xAxis.setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(7, true);

        // 🔥 АНОНИМНЫЙ ПОДКЛАСС: добавляем ★ для сегодня
        xAxis.setValueFormatter(new DayAxisValueFormatter(startOfWeek) {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                if (index >= 0 && index < 7) {
                    LocalDate currentDate = startDate.plusDays(index);
                    if (LocalDate.now().isEqual(currentDate)) {
                        return dayLabels[index] + "★"; // 🔥 Пн★
                    }
                    return dayLabels[index]; // Пн
                }
                return "";
            }
        });

        xAxis.setTextColor(Color.parseColor("#AAAAAA"));
        xAxis.setTextSize(10f);
        xAxis.setDrawGridLines(false);
        xAxis.setAvoidFirstLastClipping(true);

        // Ось Y
        chart.getAxisLeft().setEnabled(true);
        chart.getAxisLeft().setTextColor(Color.parseColor("#AAAAAA"));
        chart.getAxisLeft().setTextSize(10f);
        chart.getAxisLeft().setDrawGridLines(true);
        chart.getAxisLeft().setGridColor(Color.parseColor("#333333"));

        chart.getAxisRight().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.getDescription().setEnabled(false);

        chart.setTouchEnabled(false);
        chart.setDragEnabled(false);
        chart.setScaleEnabled(false);

        chart.invalidate();
    }
    private void drawEmptyChart(LineChart chart) {
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            entries.add(new Entry(i, 0));
        }

        LineDataSet dataSet = new LineDataSet(entries, "");
        dataSet.setColor(Color.GRAY);
        dataSet.setCircleColor(Color.GRAY);
        dataSet.setLineWidth(1f);
        dataSet.setDrawCircles(false);
        dataSet.setDrawValues(false);

        LineData lineData = new LineData(dataSet);
        chart.setData(lineData);

        // 🔥 Те же настройки оси с анонимным классом
        LocalDate today = LocalDate.now();
        LocalDate startOfWeek = today.minusDays(today.getDayOfWeek().getValue() - 1);

        com.github.mikephil.charting.components.XAxis xAxis = chart.getXAxis();
        xAxis.setEnabled(true);
        xAxis.setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(7, true);

        // 🔥 Тот же анонимный класс
        xAxis.setValueFormatter(new DayAxisValueFormatter(startOfWeek) {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                if (index >= 0 && index < 7) {
                    LocalDate currentDate = startDate.plusDays(index);
                    if (LocalDate.now().isEqual(currentDate)) {
                        return dayLabels[index] + "★";
                    }
                    return dayLabels[index];
                }
                return "";
            }
        });

        xAxis.setTextColor(Color.parseColor("#AAAAAA"));
        xAxis.setTextSize(10f);
        xAxis.setDrawGridLines(false);

        chart.getAxisLeft().setEnabled(true);
        chart.getAxisLeft().setTextColor(Color.parseColor("#AAAAAA"));
        chart.getAxisLeft().setTextSize(10f);
        chart.getAxisRight().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.getDescription().setEnabled(false);

        chart.invalidate();
    }
}