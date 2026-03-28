package com.example.fitnessapp;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.intent.Intents;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

/**
 * UI-тесты для SplashActivity (современный подход)
 */
@RunWith(AndroidJUnit4.class)
public class SplashActivityTest{

    private Context context;
    private ActivityScenario<SplashActivity> scenario;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        Intents.init();
        clearSharedPreferences();
    }

    @After
    public void tearDown() {
        Intents.release();
        if (scenario != null) {
            scenario.close();
        }
    }

    @Test
    public void testAllElementsVisible() {
        // === ARRANGE ===
        scenario = ActivityScenario.launch(SplashActivity.class);

        // === ASSERT ===
        onView(withId(R.id.slideshowImage)).check(matches(isDisplayed()));
        onView(withId(R.id.indicatorsContainer))
                .check(matches(withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE)));
        onView(withId(R.id.buttonStart)).check(matches(isDisplayed()));
        onView(withId(R.id.buttonLogin)).check(matches(isDisplayed()));
    }

    @Test
    public void testNavigateToRegistration() {
        // === ARRANGE ===
        scenario = ActivityScenario.launch(SplashActivity.class);

        // === ACT ===
        onView(withId(R.id.buttonStart)).perform(click());

        // === ASSERT ===
        intended(hasComponent(GenderActivity.class.getName()));
    }

    @Test
    public void testNavigateToLogin() {
        // === ARRANGE ===
        scenario = ActivityScenario.launch(SplashActivity.class);

        // === ACT ===
        onView(withId(R.id.buttonLogin)).perform(click());

        // === ASSERT ===
        intended(hasComponent(LoginActivity.class.getName()));
    }

    @Test
    public void testAutoLoginWithAuthenticatedUser() throws InterruptedException {
        // === ARRANGE: Имитируем авторизованного пользователя ===
        SharedPreferences prefs = context.getSharedPreferences("user", Context.MODE_PRIVATE);
        prefs.edit().putLong("user_id", 123L).apply();

        // === ACT ===
        scenario = ActivityScenario.launch(SplashActivity.class);

        // Ждём 2.5 секунды (AUTO_LOGIN_DELAY = 2000ms)
        Thread.sleep(2500);

        // === ASSERT ===
        intended(hasComponent(MainActivity.class.getName()));
    }

    private void clearSharedPreferences() {
        SharedPreferences prefs = context.getSharedPreferences("user", Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }
}