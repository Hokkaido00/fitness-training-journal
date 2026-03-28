package com.example.fitnessapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.widget.TextView;  // ← ДОБАВИТЬ ЭТУ СТРОКУ
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitnessapp.model.Article;
import com.example.fitnessapp.model.User;
import com.github.mikephil.charting.BuildConfig;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private ApiService apiService;
    private RecyclerView recyclerArticles;
    private ArticleAdapter articleAdapter;
    private List<Article> articleList = new ArrayList<>();

    private ProgressBar progressLoading;
    private EditText editSearch;
    private ImageView btnFilter;
    private Button tabAll, tabTraining, tabNutrition, tabScience;

    private long currentUserId;
    private boolean isAdmin = false;

    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupRetrofit();
        loadUserData();     // ← СНАЧАЛА загружаем данные
        initViews();        // ← ПОТОМ создаём адаптер с правильными isAdmin/currentUserId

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
        // Навигация
        setupBottomNav();
        ImageButton btnAddArticle = findViewById(R.id.btnAddArticle);
        btnAddArticle.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditArticleActivity.class);
            startActivityForResult(intent, 101);
        });


            findViewById(R.id.navStats).setOnClickListener(v -> {
                startActivity(new Intent(this, StatsActivity.class));
            });

        // Поиск и фильтры
        editSearch = findViewById(R.id.editSearch);
        ImageView btnFilter = findViewById(R.id.btnFilter);
        btnFilter.setOnClickListener(v -> showFilterDialog());

        // Вкладки категорий
        tabAll = findViewById(R.id.tabAll);
        tabTraining = findViewById(R.id.tabTraining);
        tabNutrition = findViewById(R.id.tabNutrition);
        tabScience = findViewById(R.id.tabScience);

        setupCategoryTabs();

        // RecyclerView для статей
        recyclerArticles = findViewById(R.id.recyclerArticles);
        recyclerArticles.setLayoutManager(new LinearLayoutManager(this));
        articleAdapter = new ArticleAdapter(articleList, isAdmin, currentUserId,
                this::openArticleDetail,
                this::openArticleEdit,
                this::deleteArticle);
        recyclerArticles.setAdapter(articleAdapter);

        progressLoading = findViewById(R.id.progressLoading);

        // Загрузка статей
        loadArticles("all");


        setupAdminFeatures(btnAddArticle);

    }

    private void setupAdminFeatures(ImageButton btnAddArticle) {
        if (isAdmin) {
            btnAddArticle.setVisibility(View.VISIBLE);
        } else {
            btnAddArticle.setVisibility(View.GONE);
        }
    }
    private void deleteArticle(Article article) {
        if (!isAdmin) {
            Toast.makeText(this, "Только админ может удалять", Toast.LENGTH_SHORT).show();
            return;
        }

        progressLoading.setVisibility(View.VISIBLE);

        // 🔹 Получаем роль как String:
        String role = getSharedPreferences("user", MODE_PRIVATE).getString("role", "user");

        apiService.deleteArticle(article.getId(), role).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                progressLoading.setVisibility(View.GONE);
                if (response.isSuccessful() || response.code() == 204) {
                    // Удаляем из локального списка
                    articleList.removeIf(a -> a.getId().equals(article.getId()));
                    articleAdapter.notifyItemRemoved(articleList.indexOf(article));

                    Toast.makeText(MainActivity.this, "Статья удалена ✓", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Ошибка: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                progressLoading.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Нет связи с сервером", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void setupBottomNav() {
        findViewById(R.id.navProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        findViewById(R.id.navSearch).setOnClickListener(v -> {
            if (currentUserId > 0) {
                Intent intent = new Intent(this, CalorieActivity.class);
                intent.putExtra("userId", currentUserId);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Пожалуйста, войдите снова", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.navPlan).setOnClickListener(v -> {
            if (currentUserId > 0) {
                Intent intent = new Intent(this, TrainingPlanActivity.class);
                intent.putExtra("userId", currentUserId);
                startActivity(intent);
            }
        });

        // navHome и navStats можно добавить позже
    }

    private void setupCategoryTabs() {
        View.OnClickListener tabClick = v -> {
            // Сброс стилей
            resetTabStyles();
            // Применение активного стиля

            ((Button) v).setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            ContextCompat.getColor(this, R.color.blue_accent)
                    )
            );
            ((Button) v).setTextColor(getColor(android.R.color.white));

            // Фильтрация
            String category = "all";
            if (v == tabTraining) category = "Тренировки";
            else if (v == tabNutrition) category = "Питание";
            else if (v == tabScience) category = "Наука";

            loadArticles(category);
        };

        tabAll.setOnClickListener(tabClick);
        tabTraining.setOnClickListener(tabClick);
        tabNutrition.setOnClickListener(tabClick);
        tabScience.setOnClickListener(tabClick);
    }

    private void resetTabStyles() {
        Button[] tabs = {tabAll, tabTraining, tabNutrition, tabScience};
        for (Button tab : tabs) {
            tab.setBackgroundTintList(getColorStateList(R.color.input_bg));
            tab.setTextColor(getColor(android.R.color.darker_gray));
        }
    }

    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = prefs.getLong("user_id", -1);
        String role = prefs.getString("role", "user");
        isAdmin = "admin".equalsIgnoreCase(role);

        // 🔹 ЛОГИ ДЛЯ ОТЛАДКИ:
        Log.d("DEBUG", "👤 userId: " + currentUserId + ", role из prefs: '" + role + "', isAdmin: " + isAdmin);

        // 🔹 СРАЗУ применяем роль из SharedPreferences (не ждём ответа сервера!)
        ImageButton btnAddArticle = findViewById(R.id.btnAddArticle);
        if (btnAddArticle != null) {
            setupAdminFeatures(btnAddArticle);  // ← Покажем кнопку сразу, если админ в prefs
        }

        if (currentUserId > 0) {
            // Загружаем полные данные с сервера (опционально, для обновления)
            apiService.getUser(currentUserId).enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> call, Response<User> response) {
                    Log.d("DEBUG", "📡 API ответ: " + response.code() + ", успешен: " + response.isSuccessful());

                    if (response.isSuccessful() && response.body() != null) {
                        User user = response.body();

                        // Обновляем приветствие
                        TextView greeting = findViewById(R.id.textGreeting);
                        if (greeting != null) {
                            String name = user.getFullName() != null ? user.getFullName().split(" ")[0] : "Друг";
                            greeting.setText("Привет, " + name + "! 👋");
                        }

                        // 🔹 Если роль на сервере отличается от локальной — обновляем
                        String serverRole = user.getRole();  // ← убедись, что в User.java есть getRole()!
                        if (serverRole != null && !serverRole.equalsIgnoreCase(role)) {
                            isAdmin = "admin".equalsIgnoreCase(serverRole);
                            Log.d("DEBUG", "🔄 Роль обновлена с сервера: " + serverRole + ", isAdmin: " + isAdmin);

                            // Обновляем видимость кнопки
                            if (btnAddArticle != null) {
                                setupAdminFeatures(btnAddArticle);
                            }
                        }
                    }
                }

                @Override
                public void onFailure(Call<User> call, Throwable t) {
                    // 🔹 ВАЖНО: не оставляй пустым!
                    Log.e("DEBUG", "❌ Ошибка загрузки пользователя: " + t.getMessage());
                    Toast.makeText(MainActivity.this, "Не удалось обновить данные профиля", Toast.LENGTH_SHORT).show();

                    // 🔹 Кнопка уже показана из prefs, ничего дополнительно делать не нужно
                }
            });
        }
    }

    private void loadArticles(String category) {
        progressLoading.setVisibility(View.VISIBLE);

        Call<List<Article>> call;
        if ("all".equals(category)) {
            call = apiService.getArticles();
        } else {
            call = apiService.getArticlesByCategory(category);
        }

        call.enqueue(new Callback<List<Article>>() {
            @Override
            public void onResponse(Call<List<Article>> call, Response<List<Article>> response) {
                progressLoading.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    articleList.clear();
                    articleList.addAll(response.body());
                    articleAdapter.updateArticles(articleList);
                } else {
                    // Заглушка для теста
                    loadMockArticles();
                }
            }

            @Override
            public void onFailure(Call<List<Article>> call, Throwable t) {
                progressLoading.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Нет связи", Toast.LENGTH_SHORT).show();
                loadMockArticles(); // Показываем тестовые данные
            }
        });
    }

    // 🔹 Заглушка для тестирования (удали после подключения API)
    private void loadMockArticles() {
        articleList.clear();

        Article a1 = new Article(1L, "Как белок влияет на рост мышц",
                "Исследования показывают, что оптимальное потребление белка...",
                "", "Д-р Алексей Петров", "25 мар 2026", 5, "Питание");
        a1.setIsPublished(true);
        a1.setAdminId(1L);
        articleList.add(a1);

        Article a2 = new Article(2L, "5 ошибок в технике приседаний",
                "Даже опытные атлеты допускают эти ошибки. Разберём...",
                "", "Тренер Михаил", "23 мар 2026", 4, "Тренировки");
        a2.setIsPublished(true);
        a2.setAdminId(1L);
        articleList.add(a2);

        Article a3 = new Article(3L, "Мифы о кардио: что говорит наука",
                "Развенчиваем популярные заблуждения о беге и жиросжигании...",
                "", "Лаборатория спорта", "20 мар 2026", 7, "Наука");
        a3.setIsPublished(true);
        a3.setAdminId(1L);
        articleList.add(a3);

        articleAdapter.updateArticles(articleList);
    }

    // 🔹 Временно: заглушки вместо реальных активностей
    private void openArticleDetail(Article article) {
        Intent intent = new Intent(this, ArticleDetailActivity.class);
        intent.putExtra("article", article);
        startActivity(intent);
    }

    private void openArticleEdit(Article article) {
        // TODO: Создать EditArticleActivity (только для админа)
        if (!isAdmin) {
            Toast.makeText(this, "Только админ может редактировать", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "Редактирование: " + article.getTitle(), Toast.LENGTH_SHORT).show();


    }

    private void showFilterDialog() {
        // Простой диалог фильтрации
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Фильтр статей")
                .setItems(new String[]{"Сначала новые", "Сначала старые", "Самые популярные"},
                        (d, which) -> {
                            // TODO: реализовать сортировку
                            Toast.makeText(this, "Сортировка: " + which, Toast.LENGTH_SHORT).show();
                        })
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 101 && resultCode == RESULT_OK) {
            // Обновить ленту после создания/редактирования
            loadArticles("all");
        }
    }
}