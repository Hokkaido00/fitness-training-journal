package com.example.fitnessapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.InputType;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitnessapp.model.DrinkItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DrinkSelectionActivity extends AppCompatActivity {

    private List<DrinkItem> drinkCache = Arrays.asList(
            new DrinkItem(1L, "Вода", 250, R.drawable.ic_water),
            new DrinkItem(2L, "Чай", 200, R.drawable.ic_tea),
            new DrinkItem(3L, "Кофе", 150, R.drawable.ic_coffee),
            new DrinkItem(4L, "Сок", 200, R.drawable.ic_juice)
    );

    private EditText editTextSearch;
    private DrinkAdapter adapter;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drink_selection);

        editTextSearch = findViewById(R.id.editTextSearch);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new DrinkAdapter();
        recyclerView.setAdapter(adapter);
        adapter.setDrinks(drinkCache);

        adapter.setOnDrinkClickListener(drink -> {
            Intent result = new Intent();
            result.putExtra("drink_id", drink.getId());
            setResult(RESULT_OK, result);
            finish();
        });

        findViewById(R.id.btnCustom).setOnClickListener(v -> showCustomDialog());
        findViewById(R.id.btnAddCustom).setOnClickListener(v ->
                startActivity(new Intent(this, AddCustomDrinkActivity.class))
        );

        // 🔍 Добавляем поиск
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                filterDrinks(s.toString());
            }
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });
    }

    private void filterDrinks(String query) {
        List<DrinkItem> filtered = new ArrayList<>();
        for (DrinkItem drink : drinkCache) {
            if (drink.getDrinkName().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(drink);
            }
        }
        adapter.setDrinks(filtered);
    }

    private void showCustomDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Сколько воды вы выпили?");

        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("Объём в мл");
        builder.setView(input);

        builder.setPositiveButton("Добавить", (dialog, which) -> {
            String mlStr = input.getText().toString().trim();
            if (!mlStr.isEmpty()) {
                try {
                    int ml = Integer.parseInt(mlStr);
                    if (ml > 0) {
                        Intent result = new Intent();
                        result.putExtra("custom_ml", ml);
                        setResult(RESULT_OK, result);
                        finish();
                    }
                } catch (NumberFormatException e) {

                }
            }
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }
}