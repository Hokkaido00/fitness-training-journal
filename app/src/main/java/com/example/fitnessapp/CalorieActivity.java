package com.example.fitnessapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.fitnessapp.model.DailyRecord;
import com.example.fitnessapp.model.DrinkItem;
import com.example.fitnessapp.model.FoodItem;
import com.example.fitnessapp.model.MealItem;
import com.example.fitnessapp.model.User;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class CalorieActivity extends AppCompatActivity {

    // 🔹 UI элементы
    private TextView textResult, textWaterAmount, textWaterStats, textWaterStatsDetail;
    private TextView textCalories, textCurrentWeight, textHeight, textGoal, textSelectedDate;
    private ProgressBar circleCalories, circleWater;
    private Button buttonSave, btnSelectDate, btnChangeCriteria, btnAddWater;

    private long currentUserId = -1;

    // 🔹 Данные
    private DailyRecord currentRecord;
    private Map<String, List<FoodItem>> selectedMeals = new HashMap<>();
    private List<DrinkItem> selectedDrinks = new ArrayList<>();
    private List<MealItem> loadedMeals = new ArrayList<>();
    private List<DrinkItem> loadedDrinks = new ArrayList<>();

    // 🔹 Сервисы
    private ApiService apiService;
    private String gender;
    private float currentWeightKg;
    private int heightCm;
    private int goal;

    // 🔹 Константы
    private static final int REQUEST_CODE_GOAL_SETTINGS = 7;
    private static final int REQUEST_CODE_BREAKFAST = 1;
    private static final int REQUEST_CODE_SECOND_BREAKFAST = 2;
    private static final int REQUEST_CODE_LUNCH = 3;
    private static final int REQUEST_CODE_AFTERNOON_SNACK = 4;
    private static final int REQUEST_CODE_DINNER = 5;
    private static final int REQUEST_CODE_SECOND_DINNER = 6;
    private static final int REQUEST_CODE_DRINK = 100;

    private LocalDate selectedDate = LocalDate.now();
    private List<FoodItem> foodCache = new ArrayList<>();
    private final List<DrinkItem> drinkCache = Arrays.asList(
            new DrinkItem(1L, "Вода", 250, R.drawable.ic_water),
            new DrinkItem(2L, "Чай", 200, R.drawable.ic_tea),
            new DrinkItem(3L, "Кофе", 150, R.drawable.ic_coffee),
            new DrinkItem(4L, "Сок", 200, R.drawable.ic_juice)
    );

    private boolean mealsLoaded = false;
    private boolean drinksLoaded = false;

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("selectedDate", selectedDate.toString());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calorie);
        findViewById(R.id.navStats).setOnClickListener(v -> {
            Intent intent = new Intent(this, StatsActivity.class);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });
        // Восстановление даты
        if (savedInstanceState != null && savedInstanceState.containsKey("selectedDate")) {
            try {
                selectedDate = LocalDate.parse(savedInstanceState.getString("selectedDate"));
            } catch (Exception e) {
                selectedDate = LocalDate.now();
            }
        }

        initFoodCache();
        initViews();
        setupRetrofit();

        currentUserId = getSharedPreferences("user", MODE_PRIVATE).getLong("user_id", -1);
        if (currentUserId <= 0) {
            Toast.makeText(this, "Ошибка: пользователь не авторизован", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadUserDataFromPrefs();
        loadRecordForDate(selectedDate);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentUserId > 0) {
            loadRecordForDate(selectedDate);
        }
    }

    private void setupRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                // Пример того, как должно быть:
                .baseUrl("http://10.0.2.2:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);
    }

    // 🔹 Привязка View к новым ID из современного макета
    private void initViews() {
        // Текстовые поля
        textResult = findViewById(R.id.textResult);
        textWaterAmount = findViewById(R.id.textWaterAmount);
        textWaterStats = findViewById(R.id.textWaterStats);
        textWaterStatsDetail = findViewById(R.id.textWaterStatsDetail);
        textCalories = findViewById(R.id.textCalories);
        textCurrentWeight = findViewById(R.id.textCurrentWeight);
        textHeight = findViewById(R.id.textHeight);
        textGoal = findViewById(R.id.textGoal);
        textSelectedDate = findViewById(R.id.textSelectedDate);

        // Прогресс-бары
        circleCalories = findViewById(R.id.circleCalories);
        circleWater = findViewById(R.id.circleWater);

        // Кнопки
        buttonSave = findViewById(R.id.buttonSave);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnChangeCriteria = findViewById(R.id.buttonChangeCriteria);
        btnAddWater = findViewById(R.id.btnAddWater);

        // 🔹 Настройка кнопок из item_meal_row.xml
        setupMealRowButtons();

        // 🔹 Настройка иконок и названий приёмов пищи ← ДОБАВИТЬ ЭТО!
        setupMealRows();

        // 🔹 Обработчики основных кнопок
        btnChangeCriteria.setOnClickListener(v -> openGoalSettings());
        btnSelectDate.setOnClickListener(v -> showDatePicker());
        btnAddWater.setOnClickListener(v -> openDrinkSelection());

        // Навигация
        findViewById(R.id.btnTrainingPlan).setOnClickListener(v -> {
            Intent intent = new Intent(CalorieActivity.this, TrainingPlanActivity.class);
            intent.putExtra("goal", goal);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });
        findViewById(R.id.navHome).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
        });
        findViewById(R.id.navProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });

        updateSelectedDateText();
    }

    // 🔹 Настройка кнопок "+" для приёмов пищи (из include item_meal_row)
    private void setupMealRowButtons() {
        setupMealButton(R.id.rowBreakfast, "breakfast", REQUEST_CODE_BREAKFAST);
        setupMealButton(R.id.rowSecondBreakfast, "second_breakfast", REQUEST_CODE_SECOND_BREAKFAST);
        setupMealButton(R.id.rowLunch, "lunch", REQUEST_CODE_LUNCH);
        setupMealButton(R.id.rowAfternoonSnack, "afternoon_snack", REQUEST_CODE_AFTERNOON_SNACK);
        setupMealButton(R.id.rowDinner, "dinner", REQUEST_CODE_DINNER);
        setupMealButton(R.id.rowSecondDinner, "second_dinner", REQUEST_CODE_SECOND_DINNER);
    }

    private void setupMealButton(int rowId, String mealTime, int requestCode) {
        View row = findViewById(rowId);
        if (row != null) {
            ImageButton btnAdd = row.findViewById(R.id.btnAddMeal);
            if (btnAdd != null) {
                btnAdd.setOnClickListener(v -> openFoodSelection(mealTime, requestCode));
            }
        }
    }


    private void initFoodCache() {
        foodCache.add(new FoodItem(1L, "Яичница", 150, R.drawable.ic_eggs));
        foodCache.add(new FoodItem(2L, "Овсянка", 350, R.drawable.ic_oatmeal));
        foodCache.add(new FoodItem(3L, "Банан", 89, R.drawable.ic_banana));
        foodCache.add(new FoodItem(4L, "Куриная грудка", 165, R.drawable.ic_chicken));
        foodCache.add(new FoodItem(5L, "Рис", 130, R.drawable.ic_rice));
        foodCache.add(new FoodItem(6L, "Салат", 50, R.drawable.ic_salad));
    }
    private void setupMealRows() {
        setupMealRow(R.id.rowBreakfast, "Завтрак", R.drawable.ic_breakfast);
        setupMealRow(R.id.rowSecondBreakfast, "Второй завтрак", R.drawable.ic_snack);
        setupMealRow(R.id.rowLunch, "Обед", R.drawable.ic_lunch);
        setupMealRow(R.id.rowAfternoonSnack, "Полдник", R.drawable.ic_snack);
        setupMealRow(R.id.rowDinner, "Ужин", R.drawable.ic_dinner);
        setupMealRow(R.id.rowSecondDinner, "Второй ужин", R.drawable.ic_dinner);
    }

    private void setupMealRow(int rowId, String title, int iconRes) {
        View row = findViewById(rowId);
        if (row != null) {
            TextView tv = row.findViewById(R.id.textMealName);
            ImageView iv = row.findViewById(R.id.imageMealIcon); // ← теперь работает с импортом

            if (tv != null) tv.setText(title);
            if (iv != null) iv.setImageResource(iconRes); // ← теперь работает

            ImageButton btnAdd = row.findViewById(R.id.btnAddMeal);
            if (btnAdd != null) {
                String mealTime = getMealTimeByRowId(rowId);
                int requestCode = getRequestCodeByRowId(rowId);
                if (requestCode != -1) {
                    btnAdd.setOnClickListener(v -> openFoodSelection(mealTime, requestCode));
                }
            }
        }
    }

    // 🔹 Вместо switch — используем if-else
    private String getMealTimeByRowId(int rowId) {
        if (rowId == R.id.rowBreakfast) return "breakfast";
        else if (rowId == R.id.rowSecondBreakfast) return "second_breakfast";
        else if (rowId == R.id.rowLunch) return "lunch";
        else if (rowId == R.id.rowAfternoonSnack) return "afternoon_snack";
        else if (rowId == R.id.rowDinner) return "dinner";
        else if (rowId == R.id.rowSecondDinner) return "second_dinner";
        else return "";
    }

    private int getRequestCodeByRowId(int rowId) {
        if (rowId == R.id.rowBreakfast) return REQUEST_CODE_BREAKFAST;
        else if (rowId == R.id.rowSecondBreakfast) return REQUEST_CODE_SECOND_BREAKFAST;
        else if (rowId == R.id.rowLunch) return REQUEST_CODE_LUNCH;
        else if (rowId == R.id.rowAfternoonSnack) return REQUEST_CODE_AFTERNOON_SNACK;
        else if (rowId == R.id.rowDinner) return REQUEST_CODE_DINNER;
        else if (rowId == R.id.rowSecondDinner) return REQUEST_CODE_SECOND_DINNER;
        else return -1;
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        if (selectedDate != null) {
            c.set(selectedDate.getYear(), selectedDate.getMonthValue() - 1, selectedDate.getDayOfMonth());
        }
        new DatePickerDialog(this, (view, y, m, d) -> {
            selectedDate = LocalDate.of(y, m + 1, d);
            updateSelectedDateText();
            loadRecordForDate(selectedDate);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateSelectedDateText() {
        String formatted = selectedDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault()));
        textSelectedDate.setText("📅 " + formatted);
    }

    private void loadRecordForDate(LocalDate date) {
        mealsLoaded = false;
        drinksLoaded = false;
        String dateString = formatDate(date);

        apiService.getRecordByDate(currentUserId, dateString).enqueue(new Callback<DailyRecord>() {
            @Override
            public void onResponse(Call<DailyRecord> call, Response<DailyRecord> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentRecord = response.body();
                } else {
                    currentRecord = new DailyRecord();
                    currentRecord.setRecordDate(dateString);
                    currentRecord.setUserId(currentUserId);
                    currentRecord.setTargetCalories(2000);
                    currentRecord.setTargetWaterMl(3200);
                }
                loadMealsForDate(date);
                loadDrinksForDate(date);
            }

            @Override
            public void onFailure(Call<DailyRecord> call, Throwable t) {
                Toast.makeText(CalorieActivity.this, "Ошибка загрузки записи", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openGoalSettings() {
        Intent intent = new Intent(this, GoalSettingsActivity.class);
        intent.putExtra("currentGoal", goal);
        intent.putExtra("currentWeightKg", currentWeightKg);
        intent.putExtra("targetWeight", getTargetWeightFromPrefs());
        startActivityForResult(intent, REQUEST_CODE_GOAL_SETTINGS);
    }

    private float getTargetWeightFromPrefs() {
        return getSharedPreferences("user", MODE_PRIVATE).getFloat("target_weight", currentWeightKg);
    }

    private void loadUserDataFromPrefs() {
        SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
        gender = prefs.getString("gender", "male");
        currentWeightKg = prefs.getFloat("weight_kg", 70f);
        heightCm = prefs.getInt("height_cm", 175);
        goal = prefs.getInt("goal", 3);
        updateUiWithUserData();
    }

    private void updateUiWithUserData() {
        String goalText;
        switch (goal) {
            case 1: goalText = "Набор массы"; break;
            case 2: goalText = "Повышение силы"; break;
            case 3: goalText = "Похудение"; break;
            case 4: goalText = "Спорт"; break;
            default: goalText = "Неизвестно";
        }
        textCurrentWeight.setText(String.format("%.1f кг", currentWeightKg));
        textHeight.setText(heightCm + " см");
        textGoal.setText(goalText);
        calculateCalories();
    }

    private void calculateCalories() {
        SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
        int age = prefs.getInt("age", 30);
        int height = prefs.getInt("height_cm", 175);
        int activityLevel = prefs.getInt("activity_level", 2);

        int[] multipliers = {1200, 1375, 1550, 1725, 1900};
        float activityMultiplier = multipliers[activityLevel] / 1000f;

        float bmr = "male".equals(gender)
                ? (10 * currentWeightKg) + (6.25f * height) - (5 * age) + 5
                : (10 * currentWeightKg) + (6.25f * height) - (5 * age) - 161;

        float maintenance = bmr * activityMultiplier;
        float dailyCalories = maintenance;

        if (goal == 3) dailyCalories = maintenance - 500;
        else if (goal == 1) dailyCalories = maintenance + 300;

        textResult.setText(String.format(
                "Ваша дневная норма:\n%.0f ккал\n(поддержание: %.0f ккал)",
                dailyCalories, maintenance
        ));
    }

    private void updateCircularProgress(int consumed, int target) {
        if (target <= 0) {
            textCalories.setText("0");
            circleCalories.setProgress(0);
            return;
        }
        int percent = Math.min(100, (int) ((float) consumed / target * 100));
        textCalories.setText(String.valueOf(consumed));
        circleCalories.setProgress(percent);
    }

    private void openFoodSelection(String mealTime, int requestCode) {
        Intent intent = new Intent(this, FoodSelectionActivity.class);
        intent.putExtra("meal_time", mealTime);
        startActivityForResult(intent, requestCode);
    }

    private void openDrinkSelection() {
        Intent intent = new Intent(this, DrinkSelectionActivity.class);
        startActivityForResult(intent, REQUEST_CODE_DRINK);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_GOAL_SETTINGS) {
            if (resultCode == RESULT_OK && data != null) {
                goal = data.getIntExtra("newGoal", goal);
                float targetWeight = data.getFloatExtra("newTargetWeight", currentWeightKg);
                int newAge = data.getIntExtra("newAge", 30);
                int newHeight = data.getIntExtra("newHeight", heightCm);
                int newActivityLevel = data.getIntExtra("newActivityLevel", 2);
                float newCurrentWeight = data.getFloatExtra("newCurrentWeight", currentWeightKg);

                currentWeightKg = newCurrentWeight;
                heightCm = newHeight;

                SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
                prefs.edit()
                        .putFloat("weight_kg", newCurrentWeight)
                        .putFloat("target_weight", targetWeight)
                        .putInt("goal", goal)
                        .putInt("age", newAge)
                        .putInt("height_cm", newHeight)
                        .putInt("activity_level", newActivityLevel)
                        .apply();

                calculateCalories();
                updateUiWithUserData();
            }
            return;
        }

        if (resultCode != RESULT_OK || data == null) return;

        if (requestCode == REQUEST_CODE_DRINK) {
            long drinkId = data.getLongExtra("drink_id", -1);
            int customMl = data.getIntExtra("custom_ml", 0);

            DrinkItem drink = null;
            if (drinkId != -1) {
                drink = findDrinkById(drinkId);
            } else if (customMl > 0) {
                drink = new DrinkItem(null, "Вода", customMl, R.drawable.ic_water);
            }

            if (drink != null) {
                selectedDrinks.add(drink);
                updateDrinkDisplay();

                DrinkItem dbDrink = new DrinkItem();
                dbDrink.setUserId(currentUserId);
                dbDrink.setDrinkName(drink.getDrinkName());
                dbDrink.setMl(drink.getMl());
                dbDrink.setDrinkDate(formatDate(selectedDate));

                apiService.saveDrink(dbDrink).enqueue(new Callback<DrinkItem>() {
                    @Override
                    public void onResponse(Call<DrinkItem> call, Response<DrinkItem> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            loadedDrinks.add(response.body());
                        }
                    }
                    @Override
                    public void onFailure(Call<DrinkItem> call, Throwable t) {
                        Toast.makeText(CalorieActivity.this, "Нет связи", Toast.LENGTH_SHORT).show();
                    }
                });
                updateWaterProgress(0);
            }

        } else {
            String mealTime = data.getStringExtra("meal_time");
            long foodId = data.getLongExtra("food_id", -1);
            FoodItem food = findFoodById(foodId);

            if (food != null) {
                selectedMeals.putIfAbsent(mealTime, new ArrayList<>());
                selectedMeals.get(mealTime).add(food);
                updateMealDisplay(mealTime);
                updateTotalCalories();

                MealItem meal = new MealItem();
                meal.setUserId(currentUserId);
                meal.setMealTime(mealTime);
                meal.setFoodId(food.id);
                meal.setFoodName(food.name);
                meal.setCalories(food.caloriesPer100g);
                meal.setMealDate(formatDate(selectedDate));

                apiService.saveMeal(meal).enqueue(new Callback<MealItem>() {
                    @Override
                    public void onResponse(Call<MealItem> call, Response<MealItem> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            loadedMeals.add(response.body());
                        }
                    }
                    @Override
                    public void onFailure(Call<MealItem> call, Throwable t) {
                        Toast.makeText(CalorieActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }
    }

    private FoodItem findFoodById(long id) {
        return foodCache.stream().filter(f -> f.id == id).findFirst().orElse(null);
    }

    private DrinkItem findDrinkById(long id) {
        return drinkCache.stream().filter(d -> d.getId() != null && d.getId() == id).findFirst().orElse(null);
    }

    private void updateMealDisplay(String mealTime) {
        int containerId;
        switch (mealTime) {
            case "breakfast": containerId = R.id.containerBreakfast; break;
            case "second_breakfast": containerId = R.id.containerSecondBreakfast; break;
            case "lunch": containerId = R.id.containerLunch; break;
            case "afternoon_snack": containerId = R.id.containerAfternoonSnack; break;
            case "dinner": containerId = R.id.containerDinner; break;
            case "second_dinner": containerId = R.id.containerSecondDinner; break;
            default: return;
        }

        LinearLayout container = findViewById(containerId);
        if (container == null) return;
        container.removeAllViews();

        List<FoodItem> foods = selectedMeals.get(mealTime);
        if (foods != null) {
            for (FoodItem food : foods) {
                MealItem foundMeal = null;
                for (MealItem m : loadedMeals) {
                    if (m.getFoodName().equals(food.name) && m.getMealTime().equals(mealTime)) {
                        foundMeal = m;
                        break;
                    }
                }
                final MealItem mealToDelete = foundMeal;

                TextView tv = new TextView(this);
                tv.setText("• " + food.name);
                tv.setTextColor(getResources().getColor(R.color.white, null));
                tv.setTextSize(14);
                tv.setPadding(0, 8, 0, 8);
                tv.setOnClickListener(v -> {
                    new AlertDialog.Builder(this)
                            .setTitle("Удалить блюдо?")
                            .setMessage("Вы точно хотите удалить \"" + food.name + "\"?")
                            .setPositiveButton("Да", (d, w) -> {
                                if (mealToDelete != null && mealToDelete.getId() != null) {
                                    apiService.deleteMeal(mealToDelete.getId()).enqueue(new Callback<Void>() {
                                        @Override
                                        public void onResponse(Call<Void> call, Response<Void> response) {
                                            if (response.isSuccessful()) {
                                                foods.remove(food);
                                                loadedMeals.remove(mealToDelete);
                                                updateMealDisplay(mealTime);
                                                loadRecordForDate(selectedDate);
                                            }
                                        }
                                        @Override
                                        public void onFailure(Call<Void> call, Throwable t) {
                                            Toast.makeText(CalorieActivity.this, "Нет связи", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                }
                            })
                            .setNegativeButton("Нет", null)
                            .show();
                });
                container.addView(tv);
            }
        }
    }

    private void updateDrinkDisplay() {
        LinearLayout container = findViewById(R.id.containerDrinks);
        if (container == null) return;
        container.removeAllViews();

        for (DrinkItem drink : selectedDrinks) {
            DrinkItem foundDrink = null;
            for (DrinkItem d : loadedDrinks) {
                if ((d.getId() != null && d.getId().equals(drink.getId())) ||
                        (d.getDrinkName().equals(drink.getDrinkName()) && d.getMl() != null && d.getMl().equals(drink.getMl()))) {
                    foundDrink = d;
                    break;
                }
            }
            final DrinkItem drinkToDelete = foundDrink;

            TextView tv = new TextView(this);
            tv.setText("• " + drink.getDrinkName() + " (" + drink.getMl() + " мл)");
            tv.setTextColor(getResources().getColor(R.color.white, null));
            tv.setTextSize(14);
            tv.setPadding(0, 8, 0, 8);
            tv.setOnClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setTitle("Удалить напиток?")
                        .setMessage("Вы точно хотите удалить \"" + drink.getDrinkName() + "\"?")
                        .setPositiveButton("Да", (d, w) -> {
                            if (drinkToDelete != null && drinkToDelete.getId() != null) {
                                apiService.deleteDrink(drinkToDelete.getId()).enqueue(new Callback<Void>() {
                                    @Override
                                    public void onResponse(Call<Void> call, Response<Void> response) {
                                        if (response.isSuccessful()) {
                                            selectedDrinks.remove(drink);
                                            loadedDrinks.remove(drinkToDelete);
                                            updateDrinkDisplay();
                                            loadRecordForDate(selectedDate);
                                        }
                                    }
                                    @Override
                                    public void onFailure(Call<Void> call, Throwable t) {
                                        Toast.makeText(CalorieActivity.this, "Нет связи", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                        })
                        .setNegativeButton("Нет", null)
                        .show();
            });
            container.addView(tv);
        }
    }

    private void updateTotalCalories() {
        int total = calculateTotalCalories();
        SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
        int target = prefs.getInt("calorie_target", 2000);
        updateCircularProgress(total, target);
    }

    private void showWaterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Сколько воды вы выпили?");
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("Объём в мл");
        builder.setView(input);
        builder.setPositiveButton("Добавить", (d, w) -> {
            String mlStr = input.getText().toString().trim();
            if (!mlStr.isEmpty()) {
                try {
                    int ml = Integer.parseInt(mlStr);
                    updateWaterProgress(ml);
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Введите число", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void updateWaterProgress(int addedMl) {
        if (addedMl > 0) {
            selectedDrinks.add(new DrinkItem(null, "Вода", addedMl, R.drawable.ic_water));
            updateDrinkDisplay();
        }
        int totalMl = calculateTotalWaterMl();
        updateWaterDisplay(totalMl);
    }

    // 🔹 Обновление обоих TextView для воды
    private void updateWaterDisplay(int totalMl) {
        float liters = totalMl / 1000f;
        textWaterAmount.setText(String.format("%.1f", liters));

        int waterPercent = (int) ((float) totalMl / 3200 * 100);
        circleWater.setProgress(waterPercent);

        float remaining = Math.max(0, 3.2f - liters);

        // Обновляем оба текста
        String stats = String.format("Выпито: %.1f л из 3,2 л", liters);
        textWaterStats.setText(stats);
        textWaterStatsDetail.setText(stats + " (осталось: " + String.format("%.1f", remaining) + " л)");
    }

    private int calculateTotalWaterMl() {
        return selectedDrinks.stream().mapToInt(DrinkItem::getMl).sum();
    }

    private int calculateTotalCalories() {
        int total = 0;
        for (List<FoodItem> foods : selectedMeals.values()) {
            for (FoodItem food : foods) {
                total += food.caloriesPer100g;
            }
        }
        return total;
    }

    private void loadDrinksForDate(LocalDate date) {
        apiService.getDrinksByDate(currentUserId, formatDate(date)).enqueue(new Callback<List<DrinkItem>>() {
            @Override
            public void onResponse(Call<List<DrinkItem>> call, Response<List<DrinkItem>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    loadedDrinks = response.body();
                    selectedDrinks.clear();
                    selectedDrinks.addAll(loadedDrinks);
                    updateDrinkDisplay();
                }
                drinksLoaded = true;
                updateDiagramsIfNeeded();
            }
            @Override
            public void onFailure(Call<List<DrinkItem>> call, Throwable t) {
                Log.e("API", "Failed to load drinks", t);
                drinksLoaded = true;
                updateDiagramsIfNeeded();
            }
        });
    }

    private void loadMealsForDate(LocalDate date) {
        String dateString = formatDate(date);
        apiService.getMealsByDate(currentUserId, dateString).enqueue(new Callback<List<MealItem>>() {
            @Override
            public void onResponse(Call<List<MealItem>> call, Response<List<MealItem>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    loadedMeals = response.body();
                    selectedMeals.clear();

                    for (MealItem meal : loadedMeals) {
                        selectedMeals.putIfAbsent(meal.getMealTime(), new ArrayList<>());
                        selectedMeals.get(meal.getMealTime()).add(
                                new FoodItem(
                                        meal.getFoodId(),
                                        meal.getFoodName(),
                                        meal.getCalories(),
                                        R.drawable.ic_default_food
                                )
                        );
                    }
                    // Обновляем все контейнеры
                    updateMealDisplay("breakfast");
                    updateMealDisplay("second_breakfast");
                    updateMealDisplay("lunch");
                    updateMealDisplay("afternoon_snack");
                    updateMealDisplay("dinner");
                    updateMealDisplay("second_dinner");
                }
                mealsLoaded = true;
                updateDiagramsIfNeeded();
            }
            @Override
            public void onFailure(Call<List<MealItem>> call, Throwable t) {
                Log.e("API", "Failed to load meals", t);
                mealsLoaded = true;
                updateDiagramsIfNeeded();
            }
        });
    }

    private void updateDiagramsIfNeeded() {
        if (mealsLoaded && drinksLoaded && currentRecord != null) {
            int actualCalories = calculateTotalCalories();
            int targetCalories = currentRecord.getTargetCalories() != null ? currentRecord.getTargetCalories() : 2000;
            updateCircularProgress(actualCalories, targetCalories);

            int actualWater = calculateTotalWaterMl();
            updateWaterDisplay(actualWater);
        }
    }

    private String formatDate(LocalDate date) {
        return date.format(DateTimeFormatter.ISO_LOCAL_DATE);
    }
}