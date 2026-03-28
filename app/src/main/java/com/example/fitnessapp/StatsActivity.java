package com.example.fitnessapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fitnessapp.model.DailyRecord;
import com.example.fitnessapp.model.WorkoutSession;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class StatsActivity extends AppCompatActivity {

    private LineChart chartCalories, chartWater;
    private ApiService apiService;
    private BarChart chartWorkoutTime;

    private long currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);
        findViewById(R.id.navHome).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });
        findViewById(R.id.navProfile).setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });
        findViewById(R.id.navSearch).setOnClickListener(v -> {
            Intent intent = new Intent(this, CalorieActivity.class);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });
        findViewById(R.id.navPlan).setOnClickListener(v -> {
            Intent intent = new Intent(this, TrainingPlanActivity.class);
            intent.putExtra("userId", currentUserId);  // ← Убедись что currentUserId > 0 здесь!
            startActivity(intent);
        });
        setupRetrofit();
        initViews();
        loadUserData();
    }

    private void setupRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                // Пример того, как должно быть:
                .baseUrl("http://10.0.2.2:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);
    }

    private void initViews() {
        chartWorkoutTime = findViewById(R.id.chartWorkoutTime);

        chartCalories = findViewById(R.id.chartCaloriesWeek);
        chartWater = findViewById(R.id.chartWaterWeek);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // Настройка навигации (пример для кнопки Статистика)
        findViewById(R.id.navStats).setClickable(false); // Мы уже здесь
        // Остальные кнопки навигации добавь по аналогии с MainActivity
    }

    private void loadUserData() {
        currentUserId = getSharedPreferences("user", MODE_PRIVATE).getLong("user_id", -1);
        if (currentUserId > 0) {
            loadWeeklyStats();
        } else {
            Toast.makeText(this, "Ошибка авторизации", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    // StatsActivity.java

    private void loadWeeklyStats() {


        // 🔹 1. Загрузка калорий и воды (DailyRecord)
        apiService.getLast7Days(currentUserId).enqueue(new Callback<List<DailyRecord>>() {
            @Override
            public void onResponse(Call<List<DailyRecord>> call, Response<List<DailyRecord>> response) {

                if (response.isSuccessful() && response.body() != null) {
                    List<DailyRecord> records = response.body();
                    Log.d("STATS_LOAD", "✅ Калории/Вода: загружено " + records.size() + " записей");

                    // 🔥 Логируем КАЖДУЮ запись для отладки
                    for (int i = 0; i < Math.min(records.size(), 3); i++) { // первые 3
                        DailyRecord r = records.get(i);

                    }

                    if (!records.isEmpty()) {
                        drawCaloriesChart(records);
                        drawWaterChart(records);
                    } else {
                        drawEmptyChart(chartCalories, "Нет данных");
                        drawEmptyChart(chartWater, "Нет данных");
                    }
                } else {

                    try {
                        if (response.errorBody() != null) {

                        }
                    } catch (Exception e) { e.printStackTrace(); }
                }
            }

            @Override
            public void onFailure(Call<List<DailyRecord>> call, Throwable t) {

            }
        });

        // 🔹 2. Загрузка времени тренировок (WorkoutSession)
        apiService.getWorkoutsLast7Days(currentUserId).enqueue(new Callback<List<WorkoutSession>>() {
            @Override
            public void onResponse(Call<List<WorkoutSession>> call, Response<List<WorkoutSession>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<WorkoutSession> sessions = response.body();


                    if (!sessions.isEmpty()) {
                        drawWorkoutTimeChart(sessions);
                    } else {

                        // Можно нарисовать пустой график
                    }
                } else {

                }
            }

            @Override
            public void onFailure(Call<List<WorkoutSession>> call, Throwable t) {
;
            }
        });
    }


    // 🔹 Метод отрисовки столбчатого графика
    private void drawWorkoutTimeChart(List<WorkoutSession> sessions) {
        List<BarEntry> entries = getWeeklyWorkoutData(sessions);

        BarDataSet dataSet = new BarDataSet(entries, "Минуты");
        dataSet.setColor(Color.parseColor("#FF9800")); // Оранжевый
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(10f);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.6f); // Ширина столбцов

        chartWorkoutTime.setData(data);


        // Настройка оси X (дни)
        XAxis xAxis = chartWorkoutTime.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(7, true);
        xAxis.setTextColor(Color.parseColor("#AAAAAA"));
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                LocalDate date = LocalDate.now().minusDays(6 - (int)value);
                return date.getDayOfMonth() + "." + date.getMonthValue();
            }
        });

        chartWorkoutTime.getAxisLeft().setTextColor(Color.parseColor("#AAAAAA"));
        chartWorkoutTime.getAxisRight().setEnabled(false);
        chartWorkoutTime.getDescription().setEnabled(false);
        chartWorkoutTime.getLegend().setEnabled(false);
        chartWorkoutTime.invalidate();
    }
    // 🔹 Подготовка данных за 7 дней
    private List<BarEntry> getWeeklyWorkoutData(List<WorkoutSession> sessions) {
        List<BarEntry> entries = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = 6; i >= 0; i--) {
            LocalDate targetDate = today.minusDays(i);
            String targetDateStr = targetDate.format(DateTimeFormatter.ISO_LOCAL_DATE);

            float totalMinutes = 0;

            // Суммируем минуты за этот день (если было несколько тренировок)
            if (sessions != null) {
                for (WorkoutSession session : sessions) {
                    String dbDate = session.getWorkoutDate();
                    if (dbDate != null && dbDate.length() > 10) dbDate = dbDate.substring(0, 10);

                    if (dbDate != null && dbDate.equals(targetDateStr)) {
                        totalMinutes += (session.getDurationMinutes() != null ? session.getDurationMinutes() : 0);
                    }
                }
            }

            entries.add(new BarEntry(6 - i, totalMinutes));
        }
        return entries;
    }
    // 🔹 Метод отрисовки графика калорий
    private void drawCaloriesChart(List<DailyRecord> records) {
        List<Entry> entries = getWeeklyData(records, true); // true = калории

        LineDataSet dataSet = new LineDataSet(entries, "Ккал");
        dataSet.setColor(Color.parseColor("#F44336")); // Красный
        dataSet.setCircleColor(Color.parseColor("#F44336"));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setFillColor(Color.parseColor("#F44336"));
        dataSet.setFillAlpha(50);
        dataSet.setDrawFilled(true);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER); // Плавные линии

        setupChart(chartCalories, dataSet, "ккал");
    }

    // 🔹 Метод отрисовки графика воды
    private void drawEmptyChart(LineChart chart, String message) {
        chart.clear();

        // Рисуем линию на нуле
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < 7; i++) entries.add(new Entry(i, 0));

        LineDataSet dataSet = new LineDataSet(entries, "");
        dataSet.setColor(Color.parseColor("#555555"));
        dataSet.setDrawCircles(false);
        dataSet.setDrawValues(false);

        setupChart(chart, dataSet, "");

        // Показываем сообщение по центру (опционально)
        chart.setNoDataText(message);
        chart.setNoDataTextColor(Color.parseColor("#AAAAAA"));
        chart.invalidate();
    }
    private void drawWaterChart(List<DailyRecord> records) {
        List<Entry> entries = getWeeklyData(records, false); // false = вода

        LineDataSet dataSet = new LineDataSet(entries, "Литры");
        dataSet.setColor(Color.parseColor("#00A8FF")); // Синий
        dataSet.setCircleColor(Color.parseColor("#00A8FF"));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setFillColor(Color.parseColor("#00A8FF"));
        dataSet.setFillAlpha(50);
        dataSet.setDrawFilled(true);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        setupChart(chartWater, dataSet, "л");
    }

    // 🔹 Подготовка данных за 7 дней
    private List<Entry> getWeeklyData(List<DailyRecord> records, boolean isCalories) {
        List<Entry> entries = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // 🔥 Логируем для отладки
        Log.d("STATS_DEBUG", "📅 Сегодня: " + today + " | Записей в ответе: " + (records != null ? records.size() : 0));

        // Проходим по последним 7 дням (от старого к новому для графика слева-направо)
        for (int i = 6; i >= 0; i--) {
            LocalDate targetDate = today.minusDays(i);

            float value = 0;

            if (records != null) {
                for (DailyRecord record : records) {
                    // 🔥 НАДЕЖНЫЙ парсинг даты из базы
                    LocalDate recordDate = parseDateSafe(record.getRecordDate());

                    if (recordDate != null && recordDate.isEqual(targetDate)) {
                        if (isCalories) {
                            Integer cal = record.getActualCalories();
                            value = (cal != null) ? cal.floatValue() : 0f;
                        } else {
                            // 🔥 Вода: если в мл — делим на 1000, если в литрах — оставляем как есть
                            Integer ml = record.getActualWaterMl();
                            if (ml != null) {
                                // Если значение > 100, скорее всего это мл (1500 мл = 1.5 л)
                                value = (ml > 100) ? ml / 1000f : ml.floatValue();
                            }
                        }
                        Log.d("STATS_DEBUG", "✅ Найдено совпадение для " + targetDate + ": " + value);
                        break;
                    }
                }
            }

            entries.add(new Entry(6 - i, value));
            Log.d("STATS_DEBUG", "➕ Точка графика: день #" + (6-i) + " = " + value);
        }

        return entries;
    }

    // 🔥 Вспомогательный метод для безопасного парсинга даты
    private LocalDate parseDateSafe(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;

        try {
            // Пробуем разные форматы, которые может вернуть сервер
            if (dateStr.length() >= 10) {
                String datePart = dateStr.substring(0, 10); // "2026-03-22"
                return LocalDate.parse(datePart, DateTimeFormatter.ISO_LOCAL_DATE);
            }
            return LocalDate.parse(dateStr);
        } catch (Exception e) {
            Log.w("STATS_DEBUG", "⚠️ Не удалось распарсить дату: " + dateStr, e);
            return null;
        }
    }
    // 🔹 Общая настройка внешнего вида графика
    private void setupChart(LineChart chart, LineDataSet dataSet, String unit) {
        chart.clear();



        LineData data = new LineData(dataSet);
        chart.setData(data);

        // Ось X (Дни недели)
        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(7, true);
        xAxis.setTextColor(Color.parseColor("#AAAAAA"));
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                LocalDate date = LocalDate.now().minusDays(6 - (int)value);
                return date.getDayOfMonth() + "." + (date.getMonthValue()); // Формат "12.03"
            }
        });

        // Ось Y
        chart.getAxisLeft().setTextColor(Color.parseColor("#AAAAAA"));
        chart.getAxisRight().setEnabled(false);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);

        // Сетка
        chart.getXAxis().setDrawGridLines(false);
        chart.getAxisLeft().setDrawGridLines(true);
        chart.getAxisLeft().setGridColor(Color.parseColor("#333333"));

        chart.invalidate();
        chart.animateY(800);
    }

    private void drawEmptyCharts() {
        // Можно нарисовать графики с нулями или показать сообщение "Нет данных"
        Toast.makeText(this, "Пока нет данных за неделю", Toast.LENGTH_SHORT).show();
        // Вызови setupChart с пустыми данными, если нужно
    }
}