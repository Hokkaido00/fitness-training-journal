package com.example.fitnessapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitnessapp.model.FoodItem;

import java.util.Arrays;
import java.util.List;

public class FoodSelectionActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EditText editTextSearch;
    private FoodAdapter adapter;
    private String mealTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_selection);

        // Получаем тип приёма пищи
        mealTime = getIntent().getStringExtra("meal_time");
        if (mealTime == null) {
            Toast.makeText(this, "Ошибка: не указано время приёма", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Настраиваем заголовок
        TextView title = findViewById(R.id.textTitle);
        title.setText(getMealName(mealTime));

        // Инициализируем UI
        editTextSearch = findViewById(R.id.editTextSearch);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnAddCustom).setOnClickListener(v ->
                startActivity(new Intent(this, AddCustomFoodActivity.class))
        );

        // Создаём список блюд (только стандартные)
        List<FoodItem> foodList = Arrays.asList(
                new FoodItem(1L, "Яичница", 150, R.drawable.ic_eggs),
                new FoodItem(2L, "Овсянка", 350, R.drawable.ic_oatmeal),
                new FoodItem(3L, "Банан", 89, R.drawable.ic_banana),
                new FoodItem(4L, "Куриная грудка", 165, R.drawable.ic_chicken),
                new FoodItem(5L, "Рис", 130, R.drawable.ic_rice),
                new FoodItem(6L, "Салат", 50, R.drawable.ic_salad)
        );

        // Создаём адаптер
        adapter = new FoodAdapter(foodList, item -> {
            Intent result = new Intent();
            result.putExtra("meal_time", mealTime);
            result.putExtra("food_id", item.id);
            setResult(RESULT_OK, result);
            finish();
        });

        recyclerView.setAdapter(adapter);

        // Обработка поиска
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                adapter.filter(s.toString());
            }
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });
    }




    private String getMealName(String mealTime) {
        switch (mealTime) {
            case "breakfast": return "Завтрак";
            case "second_breakfast": return "Второй завтрак";
            case "lunch": return "Обед";
            case "afternoon_snack": return "Полдник";
            case "dinner": return "Ужин";
            case "second_dinner": return "Второй ужин";
            default: return "Еда";
        }
    }
}