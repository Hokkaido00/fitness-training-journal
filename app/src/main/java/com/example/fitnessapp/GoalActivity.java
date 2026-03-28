package com.example.fitnessapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout; // 🔹 Исправлено: был LinearLayout
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class GoalActivity extends AppCompatActivity {

    private int selectedGoalCode = 0; // 1=масса, 2=сила, 3=похудение, 4=спорт

    // 🔹 Карточки — теперь FrameLayout (как в новом XML)
    private FrameLayout cardMass, cardStrength, cardFatLoss, cardSport;

    // 🔹 Индикаторы выбора (галочки)
    private View indicatorMass, indicatorStrength, indicatorFatLoss, indicatorSport;

    // 🔹 Элементы свечения
    private View glowMass, glowStrength, glowFatLoss, glowSport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goal);

        initViews();
        setupGoalSelection();
        setupContinueButton();
    }

    /**
     * 🔹 Инициализация всех View
     */
    private void initViews() {
        // Карточки (FrameLayout!)
        cardMass = findViewById(R.id.cardMass);
        cardStrength = findViewById(R.id.cardStrength);
        cardFatLoss = findViewById(R.id.cardFatLoss);
        cardSport = findViewById(R.id.cardSport);

        // Индикаторы (галочки)
        indicatorMass = findViewById(R.id.indicatorMass);
        indicatorStrength = findViewById(R.id.indicatorStrength);
        indicatorFatLoss = findViewById(R.id.indicatorFatLoss);
        indicatorSport = findViewById(R.id.indicatorSport);

        // Свечение
        glowMass = findViewById(R.id.glowMass);
        glowStrength = findViewById(R.id.glowStrength);
        glowFatLoss = findViewById(R.id.glowFatLoss);
        glowSport = findViewById(R.id.glowSport);
    }

    /**
     * 🔹 Настройка выбора цели с анимацией
     */
    private void setupGoalSelection() {
        FrameLayout[] cards = {cardMass, cardStrength, cardFatLoss, cardSport};
        View[] indicators = {indicatorMass, indicatorStrength, indicatorFatLoss, indicatorSport};
        View[] glows = {glowMass, glowStrength, glowFatLoss, glowSport};
        int[] goalCodes = {1, 2, 3, 4}; // коды целей

        for (int i = 0; i < cards.length; i++) {
            final int index = i;

            cards[i].setOnClickListener(v -> {
                // 1️⃣ Сбросить все карточки
                resetAllCards(indicators, glows);

                // 2️⃣ Выбрать текущую
                selectCard(indicators[index], glows[index]);

                // 3️⃣ Микро-анимация нажатия
                animateCardPress(cards[index]);

                // 4️⃣ Сохранить код цели
                selectedGoalCode = goalCodes[index];
            });
        }
    }

    /**
     * 🔹 Сброс всех карточек в неактивное состояние
     */
    private void resetAllCards(View[] indicators, View[] glows) {
        for (int i = 0; i < indicators.length; i++) {
            // Скрыть галочку
            indicators[i].setVisibility(View.GONE);


            View glowView = glows[i];

            // Плавно скрыть свечение
            if (glowView.getVisibility() == View.VISIBLE) {
                glowView.animate()
                        .alpha(0f)
                        .setDuration(100)
                        .withEndAction(() -> glowView.setVisibility(View.GONE))
                        .start();
            } else {
                glowView.setVisibility(View.GONE);
                glowView.setAlpha(0f);
            }
        }
    }

    /**
     * 🔹 Активация выбранной карточки
     */
    private void selectCard(View indicator, View glow) {
        // Показать галочку
        indicator.setVisibility(View.VISIBLE);

        // Показать и анимировать свечение
        glow.setVisibility(View.VISIBLE);
        glow.setAlpha(0f);
        glow.animate()
                .alpha(1f)
                .setDuration(200)
                .setInterpolator(new DecelerateInterpolator(1.5f))
                .start();
    }

    /**
     * 🔹 Микро-анимация нажатия на карточку
     */
    private void animateCardPress(View card) {
        card.animate()
                .scaleX(0.98f)
                .scaleY(0.98f)
                .setDuration(80)
                .withEndAction(() ->
                        card.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(80)
                                .start()
                )
                .start();
    }

    /**
     * 🔹 Обработчик кнопки "Продолжить"
     */
    private void setupContinueButton() {
        findViewById(R.id.buttonContinue).setOnClickListener(v -> {
            if (selectedGoalCode == 0) {
                // 🔔 Визуальная подсказка, если ничего не выбрано
                Toast.makeText(this, "Выберите цель", Toast.LENGTH_SHORT).show();

                // 🔹 Опционально: легкая вибрация или анимация ошибки
                animateShake(findViewById(R.id.buttonContinue));
                return;
            }

            // Получаем данные из предыдущих экранов
            String gender = getIntent().getStringExtra("gender");
            float weight = getIntent().getFloatExtra("weight_kg", 70f);
            int height = getIntent().getIntExtra("height_cm", 175);

            // 🔹 Передаём ВСЕ данные в RegisterActivity
            Intent intent = new Intent(this, RegisterActivity.class);
            intent.putExtra("gender", gender);
            intent.putExtra("weight_kg", weight);
            intent.putExtra("height_cm", height);
            intent.putExtra("goal", selectedGoalCode); // 🔥 Код цели: 1, 2, 3 или 4

            startActivity(intent);
            finish();
        });
    }

    /**
     * 🔹 Анимация "тряски" для кнопки при ошибке
     */
    private void animateShake(View view) {
        view.animate()
                .translationX(10f)
                .setDuration(50)
                .withEndAction(() -> view.animate()
                        .translationX(-10f)
                        .setDuration(50)
                        .withEndAction(() -> view.animate()
                                .translationX(10f)
                                .setDuration(50)
                                .withEndAction(() -> view.animate()
                                        .translationX(0f)
                                        .setDuration(50)
                                        .start()
                                ).start()
                        ).start()
                ).start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // 🔹 Очистка анимаций при уходе с экрана (предотвращает утечки)
        if (cardMass != null) cardMass.animate().cancel();
        if (cardStrength != null) cardStrength.animate().cancel();
        if (cardFatLoss != null) cardFatLoss.animate().cancel();
        if (cardSport != null) cardSport.animate().cancel();
    }
}