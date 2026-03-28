package com.example.fitnessapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitnessapp.model.Exercise;
import com.example.fitnessapp.model.UserExercise;
import com.example.fitnessapp.model.WorkoutSession;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class TrainingPlanActivity extends AppCompatActivity {

    private long currentUserId;
    private int goal;

    // 🔹 UI: Новые ID из современного макета
    private TextView textPlanTitle, textPlanDescription, textExercisesCount;
    private TextView textTimerValue, textCountdown, textTimerStatus;
    private SeekBar seekBarTime;

    // Кнопки управления
    private Button btnStartTimer, btnPauseTimer, btnFinishTimer, btnAddExercise;
    private ImageView btnBack;

    private RecyclerView recyclerViewExercises;

    // Логика таймера
    private CountDownTimer countDownTimer;
    private long totalTimeMillis = 30 * 60 * 1000; // 30 мин по умолчанию
    private long timeLeftInMillis = totalTimeMillis;
    private boolean isTimerRunning = false;
    private ApiService apiService;          // Для запросов к серверу
    private int selectedMinutes = 30;
    private static final int REQUEST_ADD_EXERCISE = 101;
    private List<Exercise> allExercises = new ArrayList<>();
    private ExerciseAdapter adapter;
    private void setupRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()

                .baseUrl("http://10.0.2.2:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_training_plan);
        setupRetrofit();
        findViewById(R.id.navStats).setOnClickListener(v -> {
            startActivity(new Intent(this, StatsActivity.class));
        });
        findViewById(R.id.navHome).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
        });
        findViewById(R.id.navSearch).setOnClickListener(v -> {
            startActivity(new Intent(this, CalorieActivity.class));
        });
        findViewById(R.id.navProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });
        // 1. Привязка всех новых View
        initViews();

        // 2. Получение данных
        SharedPreferences prefs = getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = prefs.getLong("user_id", -1);  // ← То же имя ключа, что при сохранении!
        goal = prefs.getInt("goal", 0);  // ← Если нужно, можно и goal так брать

        Log.d("DEBUG", "👤 currentUserId из SharedPreferences: " + currentUserId);

// 🔥 Проверка: если не авторизован — на экран входа
        if (currentUserId <= 0) {
            Log.e("DEBUG", "❌ Не авторизован! Перенаправляю на Splash");
            startActivity(new Intent(this, SplashActivity.class));
            finish();
            return;
        }
        // 3. Настройка заголовка и описания
        setupHeader();

        // 4. Настройка RecyclerView
        setupRecyclerView();

        // 5. Настройка слушателей (кнопки, SeekBar)
        setupListeners();

        // 6. Загрузка упражнений
        loadExercises();
    }

    // 🔹 Метод привязки View к новым ID

    private void initViews() {
        textPlanTitle = findViewById(R.id.textPlanTitle);
        textPlanDescription = findViewById(R.id.textPlanDescription); // Новое поле
        textExercisesCount = findViewById(R.id.textExercisesCount);   // Новое поле

        textTimerValue = findViewById(R.id.textTimerValue);
        textCountdown = findViewById(R.id.textCountdown);
        textTimerStatus = findViewById(R.id.textTimerStatus);         // Новое поле
        seekBarTime = findViewById(R.id.seekBarTime);

        btnStartTimer = findViewById(R.id.btnStartTimer);
        btnPauseTimer = findViewById(R.id.btnPauseTimer);
        btnFinishTimer = findViewById(R.id.btnFinishTimer);
        btnAddExercise = findViewById(R.id.btnAddExercise);

        btnBack = findViewById(R.id.btnBack);
        recyclerViewExercises = findViewById(R.id.recyclerViewExercises);

        // Инициализация состояния кнопок
        btnPauseTimer.setEnabled(false);
        btnFinishTimer.setEnabled(false);
    }

    private void setupHeader() {
        textPlanTitle.setText(getPlanTitle(goal));

        // Динамическое описание в зависимости от цели
        String description;
        switch (goal) {
            case 1: description = "Набор массы • 45 мин • Высокая интенсивность"; break;
            case 2: description = "Развитие силы • 50 мин • Максимальные веса"; break;
            case 3: description = "Похудение • 40 мин • Кардио + сила"; break;
            case 4: description = "Спорт • 60 мин • Комплексная тренировка"; break;
            default: description = "Базовая тренировка • 30 мин";
        }
        textPlanDescription.setText(description);
    }

    private void setupRecyclerView() {
        adapter = new ExerciseAdapter(
                allExercises,
                currentUserId,
                exercise -> EditExerciseDialog.show(this, exercise, updated -> updateExerciseOnServer(updated))
        );
        recyclerViewExercises.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewExercises.setAdapter(adapter);

        // Swipe-to-delete
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }
            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direction) {
                int pos = vh.getAdapterPosition();
                Exercise ex = allExercises.get(pos);
                if (ex.isCustom()) {
                    deleteExerciseFromServer(ex.getId(), pos);
                } else {
                    Toast.makeText(TrainingPlanActivity.this, "Это базовое упражнение", Toast.LENGTH_SHORT).show();
                    adapter.notifyItemChanged(pos);
                }
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(recyclerViewExercises);
    }

    private void setupListeners() {
        // Кнопка Назад
        btnBack.setOnClickListener(v -> finish());

        // SeekBar: выбор времени
        seekBarTime.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (progress < 1) progress = 1;
                if (!isTimerRunning && fromUser) {
                    totalTimeMillis = progress * 60 * 1000;
                    timeLeftInMillis = totalTimeMillis;
                    updateTimerDisplay();
                    updateTimerLabelText(progress);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Кнопка: Начать
        btnStartTimer.setOnClickListener(v -> startWorkoutTimer());

        // Кнопка: Пауза
        btnPauseTimer.setOnClickListener(v -> {
            if (isTimerRunning) pauseTimer();
            else resumeTimer();
        });

        // Кнопка: Завершить
        btnFinishTimer.setOnClickListener(v -> finishWorkout());

        // Кнопка: Добавить упражнение
        btnAddExercise.setOnClickListener(v -> {
            Intent intent = new Intent(this, ExerciseSelectionActivity.class);
            intent.putExtra("userId", currentUserId);
            startActivityForResult(intent, REQUEST_ADD_EXERCISE);
        });
    }

    // 🔹 Логика запуска таймера и смены UI
    private void startWorkoutTimer() {
        if (isTimerRunning) return;

        // Скрываем лишнее, показываем таймер
        toggleTimerUI(true);

        timeLeftInMillis = totalTimeMillis;
        startCountDown();
        setTimerState(true);
    }

    private void startCountDown() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimerDisplay();
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                timerFinished();
            }
        }.start();
    }

    private void pauseTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            isTimerRunning = false;
            setTimerState(false);
            btnPauseTimer.setText("Continue");
            textTimerStatus.setText("⏸️ На паузе");
            Toast.makeText(this, "Тренировка на паузе", Toast.LENGTH_SHORT).show();
        }
    }

    private void resumeTimer() {
        isTimerRunning = true;
        setTimerState(true);
        btnPauseTimer.setText("Pause");
        textTimerStatus.setText("🔥 Тренировка идёт!");
        startCountDown();
    }

    private void finishWorkout() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        isTimerRunning = false;
        toggleTimerUI(false);
        setTimerState(false);
        btnPauseTimer.setText("Stop");

        // 🔹 РАСЧЕТ ФАКТИЧЕСКОГО ВРЕМЕНИ
        // Было всего (мс) - Осталось (мс) = Прошло (мс)
        long elapsedMillis = totalTimeMillis - timeLeftInMillis;

        // Переводим в минуты с округлением до ближайшей целой минуты
        // Если прошло 28 мин 40 сек -> 29 мин. Если 28 мин 10 сек -> 28 мин.
        int actualMinutes = (int) Math.round(elapsedMillis / 60000.0);

        // Защита от 0 минут (если пользователь нажал стоп сразу)
        if (actualMinutes < 1) {
            actualMinutes = 1;
        }

        Log.d("WorkoutTimer", "План: " + (totalTimeMillis/60000) + " мин, Осталось: " + (timeLeftInMillis/60000) + " мин, Факт: " + actualMinutes + " мин");

        // Сброс времени для следующего раза
        timeLeftInMillis = totalTimeMillis;
        updateTimerDisplay();

        // 🔥 СОХРАНЯЕМ ИМЕННО ФАКТИЧЕСКОЕ ВРЕМЯ
        saveWorkoutToDatabase(actualMinutes);

        Toast.makeText(this, "Тренировка завершена! Вы занимались " + actualMinutes + " мин. Отличная работа! 🎉", Toast.LENGTH_LONG).show();
    }

    // 🔹 Новый метод сохранения
    private void saveWorkoutToDatabase(int durationMinutes) {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        WorkoutSession session = new WorkoutSession(currentUserId, dateStr, durationMinutes);

        apiService.saveWorkout(session).enqueue(new Callback<WorkoutSession>() {
            @Override
            public void onResponse(Call<WorkoutSession> call, Response<WorkoutSession> response) {
                if (response.isSuccessful()) {
                    Log.d("Workout", "✅ Тренировка сохранена: " + durationMinutes + " мин");
                } else {
                    Log.e("Workout", "❌ Ошибка сохранения: " + response.code());
                }
            }
            @Override
            public void onFailure(Call<WorkoutSession> call, Throwable t) {
                Log.e("Workout", "💥 Ошибка сети: " + t.getMessage());
            }
        });
    }

    private void timerFinished() {
        toggleTimerUI(false);
        setTimerState(false);
        btnPauseTimer.setText("Стоп");
        Toast.makeText(this, "⏰ Время вышло! Ты молодец! 💪", Toast.LENGTH_LONG).show();
    }

    // 🔹 Управление состоянием кнопок и UI
    private void setTimerState(boolean running) {
        isTimerRunning = running;

        // Блокируем изменение времени и добавление упражнений во время тренировки
        seekBarTime.setEnabled(!running);
        btnAddExercise.setEnabled(!running);

        // Кнопки
        btnStartTimer.setEnabled(!running);
        btnStartTimer.setAlpha(running ? 0.5f : 1.0f);

        btnPauseTimer.setEnabled(running || !isTimerRunning); // Активна всегда, кроме случая когда таймер не запущен вовсе (но у нас логика проще)
        // В нашей логике: если running=true, то кнопка "Стоп". Если running=false (пауза), то "Продолжить".

        btnFinishTimer.setEnabled(running);
        btnFinishTimer.setAlpha(running ? 1.0f : 0.5f);

        // Статус
        if (running) {
            textTimerStatus.setText("🔥 Тренировка идёт!");
            textTimerStatus.setTextColor(getColor(android.R.color.holo_green_light));
        } else if (timeLeftInMillis < totalTimeMillis && timeLeftInMillis > 0) {
            // Пауза
            textTimerStatus.setText("⏸️ На паузе");
            textTimerStatus.setTextColor(getColor(android.R.color.holo_orange_light));
        } else {
            // Готов к старту
            textTimerStatus.setText("Готов к старту");
            textTimerStatus.setTextColor(getColor(android.R.color.darker_gray));
        }
    }

    // Переключение видимости блоков (Список vs Таймер)
    private void toggleTimerUI(boolean isTimerMode) {
        int listVisibility = isTimerMode ? View.GONE : View.VISIBLE;
        int timerVisibility = isTimerMode ? View.VISIBLE : View.GONE;

        recyclerViewExercises.setVisibility(listVisibility);
        btnAddExercise.setVisibility(listVisibility);
        seekBarTime.setVisibility(listVisibility);
        textTimerValue.setVisibility(listVisibility);

        // Блок с большим таймером (если он есть в новом дизайне как отдельная карточка или виден всегда)
        // В новом дизайне таймер внутри карточки, поэтому мы просто меняем текст/статус,
        // но если ты хочешь скрывать список полностью:

        if (isTimerMode) {
            // Прокручиваем к таймеру
            recyclerViewExercises.post(() -> {
                // Можно добавить скролл, если нужно
            });
        }
    }

    private void updateTimerDisplay() {
        int minutes = (int) (timeLeftInMillis / 1000 / 60);
        int seconds = (int) (timeLeftInMillis / 1000 % 60);
        textCountdown.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
    }

    private void updateTimerLabelText(int minutes) {
        String label = minutes + " " + getStringByCount(minutes, "минута", "минуты", "минут");
        textTimerValue.setText(label);
    }

    private void updateExercisesCount() {
        int count = allExercises.size();
        String text = count + " " + getStringByCount(count, "упражнение", "упражнения", "упражнений");
        textExercisesCount.setText(text);
    }

    private String getStringByCount(int count, String one, String few, String many) {
        int mod10 = count % 10;
        int mod100 = count % 100;
        if (mod10 == 1 && mod100 != 11) return one;
        if (mod10 >= 2 && mod10 <= 4 && (mod100 < 10 || mod100 >= 20)) return few;
        return many;
    }

    // --- Сетевые запросы (без изменений, только вызов обновления счетчика) ---

    private void updateExerciseOnServer(UserExercise exercise) {
        Retrofit retrofit = new Retrofit.Builder()
                // Пример того, как должно быть:
                .baseUrl("http://10.0.2.2:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        ApiService api = retrofit.create(ApiService.class);
        api.updateUserExercise(exercise).enqueue(new Callback<UserExercise>() {
            @Override
            public void onResponse(Call<UserExercise> call, Response<UserExercise> response) {
                if (response.isSuccessful()) loadExercises();
                else Toast.makeText(TrainingPlanActivity.this, "Ошибка сохранения", Toast.LENGTH_SHORT).show();
            }
            @Override public void onFailure(Call<UserExercise> call, Throwable t) {
                Toast.makeText(TrainingPlanActivity.this, "Нет связи", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteExerciseFromServer(long exerciseId, int position) {
        Retrofit retrofit = new Retrofit.Builder()
                // Пример того, как должно быть:
                .baseUrl("http://10.0.2.2:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        ApiService api = retrofit.create(ApiService.class);
        api.deleteUserExercise(exerciseId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    allExercises.remove(position);
                    adapter.notifyItemRemoved(position);
                    updateExercisesCount();
                } else {
                    adapter.notifyItemChanged(position);
                    Toast.makeText(TrainingPlanActivity.this, "Ошибка удаления", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<Void> call, Throwable t) {
                adapter.notifyItemChanged(position);
                Toast.makeText(TrainingPlanActivity.this, "Нет связи", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadExercises() {
        List<Exercise> baseExercises = getExercisesByGoal(goal);
        Retrofit retrofit = new Retrofit.Builder()
                // Пример того, как должно быть:
                .baseUrl("http://10.0.2.2:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        ApiService api = retrofit.create(ApiService.class);

        api.getUserExercises(currentUserId).enqueue(new Callback<List<UserExercise>>() {
            @Override
            public void onResponse(Call<List<UserExercise>> call, Response<List<UserExercise>> response) {
                allExercises.clear();
                allExercises.addAll(baseExercises);
                if (response.isSuccessful() && response.body() != null) {
                    for (UserExercise ue : response.body()) {
                        int sets = (ue.getSets() != null) ? ue.getSets() : 0;
                        int reps = (ue.getReps() != null) ? ue.getReps() : 0;
                        allExercises.add(new Exercise(
                                ue.getId(),
                                ue.getExerciseTemplateId(),
                                ue.getName(),
                                ue.getDescription(),
                                sets,
                                reps
                        ));
                    }
                }
                adapter.notifyDataSetChanged();
                updateExercisesCount();
            }
            @Override
            public void onFailure(Call<List<UserExercise>> call, Throwable t) {
                allExercises.clear();
                allExercises.addAll(baseExercises);
                adapter.notifyDataSetChanged();
                updateExercisesCount();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d("ACTIVITY_RESULT", "🔄 onActivityResult: requestCode=" + requestCode + ", resultCode=" + resultCode);
        Log.d("ACTIVITY_RESULT", "   REQUEST_ADD_EXERCISE=" + REQUEST_ADD_EXERCISE + ", RESULT_OK=" + RESULT_OK);

        if (requestCode == REQUEST_ADD_EXERCISE && resultCode == RESULT_OK) {
            Log.d("ACTIVITY_RESULT", "✅ Результат OK, вызываю loadExercises()");
            loadExercises();
        } else {
            Log.w("ACTIVITY_RESULT", "❌ Условие не выполнено: requestCode=" + requestCode + " vs " + REQUEST_ADD_EXERCISE +
                    ", resultCode=" + resultCode + " vs " + RESULT_OK);
        }  if (requestCode == REQUEST_ADD_EXERCISE && resultCode == RESULT_OK) {
            loadExercises();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }

    // --- Вспомогательные методы (заголовки, списки) ---
    private String getPlanTitle(int goal) {
        switch (goal) {
            case 1: return "План для набора массы";
            case 2: return "План для силы";
            case 3: return "План для похудения";
            case 4: return "Спортивный план";
            default: return "Базовый план";
        }
    }

    private List<Exercise> getExercisesByGoal(int goal) {
        switch (goal) {
            case 1: return Arrays.asList(
                    new Exercise(1L, "Жим лёжа", "Развитие грудных мышц", 4, 8),
                    new Exercise(2L, "Приседания", "Ноги и ягодицы", 4, 6),
                    new Exercise(3L, "Тяга штанги", "Спина и бицепс", 4, 6)
            );
            case 2: return Arrays.asList(
                    new Exercise(4L, "Становая тяга", "Общая сила", 5, 3),
                    new Exercise(5L, "Жим стоя", "Плечи и трицепс", 5, 3),
                    new Exercise(6L, "Подтягивания", "Спина и бицепс", 4, 5)
            );
            case 3: return Arrays.asList(
                    new Exercise(7L, "Бёрпи", "Кардио + всё тело", 3, 15),
                    new Exercise(8L, "Прыжки", "Выносливость", 3, 20),
                    new Exercise(9L, "Планка", "Пресс и кор", 3, 60)
            );
            case 4: return Arrays.asList(
                    new Exercise(10L, "Комплекс WOD", "Функциональная тренировка", 5, 10),
                    new Exercise(11L, "Гребля", "Выносливость", 4, 500),
                    new Exercise(12L, "Лазание по канату", "Сила хвата", 3, 3)
            );
            default: return Arrays.asList(new Exercise(13L, "Ходьба", "Активность", 1, 10000));
        }
    }
}