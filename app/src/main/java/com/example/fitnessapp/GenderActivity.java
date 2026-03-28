package com.example.fitnessapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class GenderActivity extends AppCompatActivity {

    private String selectedGender = null; // "male" или "female"

    private FrameLayout cardMale, cardFemale;
    private View indicatorMale, indicatorFemale;
    private View glowMale, glowFemale;
    private Button buttonContinue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gender);

        initViews();
        setupGenderSelection();
        setupContinueButton();
    }

    private void initViews() {
        cardMale = findViewById(R.id.cardMale);
        cardFemale = findViewById(R.id.cardFemale);
        indicatorMale = findViewById(R.id.indicatorMale);
        indicatorFemale = findViewById(R.id.indicatorFemale);
        glowMale = findViewById(R.id.glowMale);
        glowFemale = findViewById(R.id.glowFemale);
        buttonContinue = findViewById(R.id.buttonContinue);
    }

    private void setupGenderSelection() {
        cardMale.setOnClickListener(v -> selectGender("male", indicatorMale, glowMale, cardMale));
        cardFemale.setOnClickListener(v -> selectGender("female", indicatorFemale, glowFemale, cardFemale));
    }

    private void selectGender(String gender, View indicator, View glow, FrameLayout card) {
        // Сбросить другой пол
        if (gender.equals("male")) {
            resetGender(indicatorFemale, glowFemale, cardFemale);
        } else {
            resetGender(indicatorMale, glowMale, cardMale);
        }

        // Выбрать текущий
        indicator.setVisibility(View.VISIBLE);
        glow.setVisibility(View.VISIBLE);
        glow.setAlpha(0f);
        glow.animate()
                .alpha(1f)
                .setDuration(200)
                .setInterpolator(new DecelerateInterpolator(1.5f))
                .start();

        // Микро-анимация карточки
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

        // Сохранить и активировать кнопку
        selectedGender = gender;
        buttonContinue.setEnabled(true);
        buttonContinue.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#00A8FF")));
        buttonContinue.setTextColor(android.graphics.Color.WHITE);
    }

    private void resetGender(View indicator, View glow, FrameLayout card) {
        indicator.setVisibility(View.GONE);

        if (glow.getVisibility() == View.VISIBLE) {
            glow.animate()
                    .alpha(0f)
                    .setDuration(100)
                    .withEndAction(() -> glow.setVisibility(View.GONE))
                    .start();
        } else {
            glow.setVisibility(View.GONE);
            glow.setAlpha(0f);
        }
    }

    private void setupContinueButton() {
        buttonContinue.setOnClickListener(v -> {
            if (selectedGender == null) {
                Toast.makeText(this, "Выберите пол", Toast.LENGTH_SHORT).show();
                animateShake(buttonContinue);
                return;
            }

            Intent intent = new Intent(this, BodyMetricsActivity.class);
            intent.putExtra("gender", selectedGender); // "male" или "female"
            startActivity(intent);
            finish();
        });
    }

    private void animateShake(View view) {
        view.animate()
                .translationX(10f).setDuration(50)
                .withEndAction(() -> view.animate()
                        .translationX(-10f).setDuration(50)
                        .withEndAction(() -> view.animate()
                                .translationX(10f).setDuration(50)
                                .withEndAction(() -> view.animate()
                                        .translationX(0f).setDuration(50)
                                        .start()
                                ).start()
                        ).start()
                ).start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (cardMale != null) cardMale.animate().cancel();
        if (cardFemale != null) cardFemale.animate().cancel();
    }
}