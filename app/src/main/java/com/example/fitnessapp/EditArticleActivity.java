package com.example.fitnessapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.fitnessapp.model.Article;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class EditArticleActivity extends AppCompatActivity {

    private ApiService apiService;
    private Article editingArticle; // null = новая статья, не null = редактирование

    // UI
    private TextInputEditText editTitle, editExcerpt, editContent, editImageUrl, editReadTime;
    private AutoCompleteTextView spinnerCategory;
    private SwitchMaterial switchPublish;
    private Button btnSave, btnCancel,btnDelete;

    private long currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_article);

        setupRetrofit();
        initViews();
        editingArticle = (Article) getIntent().getSerializableExtra("article");
        if (editingArticle != null) {
            // 🔹 РЕЖИМ РЕДАКТИРОВАНИЯ
            fillFormWithArticle();
            btnSave.setText("Сохранить изменения");
            setTitle("Редактировать статью");
        } else {
            // 🔹 РЕЖИМ СОЗДАНИЯ
            btnSave.setText("Опубликовать");
            setTitle("Новая статья");
        }
        loadUserData();


    }

    private void setupRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);
    }

    private void initViews() {
        btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setOnClickListener(v -> {
            if (editingArticle != null && editingArticle.getId() != null) {
                new AlertDialog.Builder(this)
                        .setTitle("Удалить статью?")
                        .setMessage("Вы точно хотите удалить \"" + editingArticle.getTitle() + "\"?\nЭто действие нельзя отменить.")
                        .setPositiveButton("Удалить", (d, w) -> deleteArticleFromServer())
                        .setNegativeButton("Отмена", null)
                        .show();
            }
        });
        editTitle = findViewById(R.id.editTitle);
        editExcerpt = findViewById(R.id.editExcerpt);
        editContent = findViewById(R.id.editContent);
        editImageUrl = findViewById(R.id.editImageUrl);
        editReadTime = findViewById(R.id.editReadTime);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        switchPublish = findViewById(R.id.switchPublish);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // Настройка категорий
        String[] categories = {"Тренировки", "Питание", "Наука", "Восстановление", "Мотивация"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, categories);
        spinnerCategory.setAdapter(adapter);

        // Кнопки
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveArticle());
    }

    private void loadUserData() {
        currentUserId = getSharedPreferences("user", MODE_PRIVATE).getLong("user_id", -1);
    }

    private void fillFormWithArticle() {
        if (editingArticle != null && editingArticle.getId() != null) {
            btnDelete.setVisibility(View.VISIBLE);
        }

        if (editingArticle == null) return;

        editTitle.setText(editingArticle.getTitle());
        editExcerpt.setText(editingArticle.getExcerpt());
        editContent.setText(editingArticle.getContent());
        editImageUrl.setText(editingArticle.getImageUrl());
        editReadTime.setText(String.valueOf(editingArticle.getReadTimeMinutes()));

        if (editingArticle.getCategory() != null) {
            spinnerCategory.setText(editingArticle.getCategory(), false);
        }

        switchPublish.setChecked(editingArticle.getIsPublished() != null && editingArticle.getIsPublished());
    }
    private void deleteArticleFromServer() {
        btnSave.setEnabled(false);
        String role = getSharedPreferences("user", MODE_PRIVATE).getString("role", "user");

        apiService.deleteArticle(editingArticle.getId(), getUserRole()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                btnSave.setEnabled(true);
                if (response.isSuccessful() || response.code() == 204) {
                    setResult(RESULT_OK);
                    Toast.makeText(EditArticleActivity.this, "Статья удалена ✓", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(EditArticleActivity.this, "Ошибка: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                btnSave.setEnabled(true);
                Toast.makeText(EditArticleActivity.this, "Нет связи", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void saveArticle() {
        // Валидация
        String title = editTitle.getText().toString().trim();
        String content = editContent.getText().toString().trim();
        if (title.length() > 500) {
            editTitle.setError("Заголовок не должен превышать 500 символов");
            editTitle.requestFocus();
            return;
        }
        if (content.length() > 50000) {  // ~50к символов = ~10к слов
            editContent.setError("Статья слишком длинная (макс. 50 000 символов)");
            editContent.requestFocus();
            return;
        }
        if (title.isEmpty()) {
            editTitle.setError("Заголовок обязателен");
            editTitle.requestFocus();
            return;
        }
        if (content.isEmpty()) {
            editContent.setError("Текст статьи обязателен");
            editContent.requestFocus();
            return;
        }

        // Сбор данных
        Article article = new Article();
        if (editingArticle != null) {
            article.setId(editingArticle.getId()); // для обновления
        }

        article.setTitle(title);
        article.setExcerpt(editExcerpt.getText().toString().trim());
        article.setContent(content);
        article.setImageUrl(editImageUrl.getText().toString().trim());
        article.setCategory(spinnerCategory.getText().toString());

        try {
            int readTime = Integer.parseInt(editReadTime.getText().toString().trim());
            article.setReadTimeMinutes(readTime);
        } catch (NumberFormatException e) {
            article.setReadTimeMinutes(5);
        }

        article.setAdminId(currentUserId);
        article.setIsPublished(switchPublish.isChecked());
        article.setAuthorName("Администратор"); // или загрузить из профиля

        // Отправка на сервер
        btnSave.setEnabled(false);
        btnSave.setText("Сохранение...");

        Call<Article> call;
        if (editingArticle != null && editingArticle.getId() != null) {
            // 🔹 РЕДАКТИРОВАНИЕ: PUT
            call = apiService.updateArticle(editingArticle.getId(), article, getUserRole());  // ← String, не Map!
        } else {
            // 🔹 СОЗДАНИЕ: POST
            call = apiService.createArticle(article, getUserRole());  // ← String!
        }

        call.enqueue(new Callback<Article>() {
            @Override
            public void onResponse(Call<Article> call, Response<Article> response) {
                btnSave.setEnabled(true);
                btnSave.setText(editingArticle != null ? "Сохранить изменения" : "Опубликовать");

                if (response.isSuccessful() && response.body() != null) {
                    setResult(RESULT_OK);
                    Toast.makeText(EditArticleActivity.this,
                            editingArticle != null ? "Статья обновлена ✓" : "Статья опубликована ✓",
                            Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(EditArticleActivity.this,
                            "Ошибка: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Article> call, Throwable t) {
                btnSave.setEnabled(true);
                btnSave.setText(editingArticle != null ? "Сохранить изменения" : "Опубликовать");
                Toast.makeText(EditArticleActivity.this, "Нет связи с сервером", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private String getUserRole() {
        return getSharedPreferences("user", MODE_PRIVATE).getString("role", "user");
    }
}