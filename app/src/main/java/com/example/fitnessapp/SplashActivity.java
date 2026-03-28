package com.example.fitnessapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private ImageView slideshowImage;
    private LinearLayout indicatorsContainer;
    private Handler handler;
    private Runnable slideshowRunnable;

    private static final int AUTO_LOGIN_DELAY = 2000;

    private static final int SLIDESHOW_INTERVAL = 3000; // 3 секунды
    private static final int FADE_DURATION = 600; // 600мс анимация

    private int[] photos = {
            R.drawable.photo1,
            R.drawable.photo2,
            R.drawable.photo3,
            R.drawable.photo4,
            R.drawable.photo5,
            R.drawable.photo6,
            R.drawable.photo7,
            R.drawable.photo8,
            R.drawable.photo9
    };

    private int currentIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        slideshowImage = findViewById(R.id.slideshowImage);
        indicatorsContainer = findViewById(R.id.indicatorsContainer);
        Button buttonStart = findViewById(R.id.buttonStart);
        Button buttonLogin = findViewById(R.id.buttonLogin);

        createIndicators();
        startSlideshow();

        // ✅ ПРОВЕРКА АВТО-ВХОДА (с задержкой 2 сек)
        new Handler(Looper.getMainLooper()).postDelayed(this::checkAuthAndProceed, AUTO_LOGIN_DELAY);

        // Кнопки — остаются для ручного входа / новой регистрации
        buttonStart.setOnClickListener(v -> {
            startActivity(new Intent(this, GenderActivity.class));
            finish();
        });

        buttonLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    // Этот метод теперь не используется, но можно оставить на будущее
    private void checkAuthAndProceed() {
        // Получаем SharedPreferences
        var prefs = getSharedPreferences("user", MODE_PRIVATE);
        long userId = prefs.getLong("user_id", -1);
        String role = prefs.getString("role", "");

        if (userId != -1) {
            // ✅ Пользователь авторизован — идём в MainActivity
            Toast.makeText(this, "👋 С возвращением!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish(); // Закрываем Splash, чтобы нельзя было вернуться назад
        }
    }

    private void createIndicators() {
        indicatorsContainer.removeAllViews();
        for (int i = 0; i < photos.length; i++) {
            ImageView dot = new ImageView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    8, 8
            );
            params.setMargins(4, 0, 4, 0);
            dot.setLayoutParams(params);
            dot.setImageResource(R.drawable.dot_inactive);
            dot.setTag(i);
            indicatorsContainer.addView(dot);
        }
        updateIndicators(0);
    }

    private void updateIndicators(int position) {
        for (int i = 0; i < indicatorsContainer.getChildCount(); i++) {
            ImageView dot = (ImageView) indicatorsContainer.getChildAt(i);
            if (i == position) {
                dot.setImageResource(R.drawable.dot_active);
            } else {
                dot.setImageResource(R.drawable.dot_inactive);
            }
        }
    }

    private void startSlideshow() {
        handler = new Handler(Looper.getMainLooper());

        slideshowRunnable = new Runnable() {
            @Override
            public void run() {
                currentIndex = (currentIndex + 1) % photos.length;
                crossFadeToPhoto(photos[currentIndex]);
                updateIndicators(currentIndex);
                handler.postDelayed(this, SLIDESHOW_INTERVAL);
            }
        };

        handler.postDelayed(slideshowRunnable, SLIDESHOW_INTERVAL);
    }

    private void crossFadeToPhoto(int photoResId) {
        slideshowImage.animate()
                .alpha(0f)
                .scaleX(1.1f)
                .scaleY(1.1f)
                .setDuration(FADE_DURATION / 2)
                .withEndAction(() -> {
                    slideshowImage.setImageResource(photoResId);
                    slideshowImage.setScaleX(1.0f);
                    slideshowImage.setScaleY(1.0f);
                    slideshowImage.animate()
                            .alpha(1f)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(FADE_DURATION / 2)
                            .start();
                })
                .start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (handler != null && slideshowRunnable != null) {
            handler.removeCallbacks(slideshowRunnable);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (handler != null && slideshowRunnable != null) {
            handler.postDelayed(slideshowRunnable, SLIDESHOW_INTERVAL);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
    }
}