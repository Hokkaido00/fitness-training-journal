package com.example.fitnessapp;

import com.example.fitnessapp.model.Article;
import com.example.fitnessapp.model.CustomDrinkRequest;
import com.example.fitnessapp.model.CustomFood;
import com.example.fitnessapp.model.CustomFoodRequest;
import com.example.fitnessapp.model.DrinkItem;
import com.example.fitnessapp.model.ExerciseTemplate;
import com.example.fitnessapp.model.MealItem;
import com.example.fitnessapp.model.DailyRecord;
import com.example.fitnessapp.model.PendingDrink;
import com.example.fitnessapp.model.PendingFood;
import com.example.fitnessapp.model.User;
import com.example.fitnessapp.model.UserExercise;
import com.example.fitnessapp.model.WorkoutSession;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.*;


public interface ApiService {
    @POST("api/auth/register")
    Call<ApiResponse> register(@Body RegisterRequest request);

    @GET("api/auth/check-email")
    Call<EmailCheckResponse> checkEmailExists(@Query("email") String email);
    @POST("api/auth/login")
    Call<ApiResponse> login(@Body LoginRequest request);

    @GET("/api/daily/today")
    Call<DailyRecord> getTodayRecord(@Query("userId") Long userId);
    @GET("/api/auth/check-activation")
    Call<String> checkActivation(@Query("userId") Long userId);
    // Еда
    @GET("/api/meals/user/{userId}/date/{date}")
    Call<List<MealItem>> getMealsByDate(
            @Path("userId") Long userId,
            @Path("date") String date
    );
    @POST("/api/meals")
    Call<MealItem> saveMeal(@Body MealItem request);

    // Напитки
    @GET("/api/drinks/user/{userId}/date/{date}")
    Call<List<DrinkItem>> getDrinksByDate(
            @Path("userId") Long userId,
            @Path("date") String date
    );
    @POST("/api/drinks")
    Call<DrinkItem> saveDrink(@Body DrinkItem request);
    @DELETE("/api/meals/{id}")
    Call<Void> deleteMeal(@Path("id") Long id);

    @DELETE("/api/drinks/{id}")
    Call<Void> deleteDrink(@Path("id") Long id);

    @GET("/api/daily/user/{userId}/date/{date}")
    Call<DailyRecord> getRecordByDate(
            @Path("userId") Long userId,
            @Path("date") String date
    );

    @GET("/api/daily/last7days")
    Call<List<DailyRecord>> getLast7Days(@Query("userId") long userId);
    @GET("/api/users/{userId}")
    Call<User> getUser(@Path("userId") long userId);
    @GET("/api/daily/{userId}")
    Call<DailyRecord> getDailyRecords(@Path("userId") long userId);
    @POST("/api/foods/custom")
    Call<CustomFood> addCustomFood(@Body CustomFoodRequest request);
    @GET("users/{id}")
    Call<User> getUser(@Path("id") Long userId);
    @POST("/api/foods/pending")
    Call<PendingFood> submitPendingFood(@Body CustomFoodRequest request);
    @POST("/api/drinks/pending")
    Call<PendingDrink> submitPendingDrink(@Body CustomDrinkRequest request);

    // com.example.fitnessapp.ApiService

    @GET("/api/exercises/all")
    Call<List<ExerciseTemplate>> getAllExercises();

    @GET("/api/exercises/user/{userId}")
    Call<List<UserExercise>> getUserExercises(@Path("userId") Long userId);

    @POST("/api/exercises/user")
    Call<UserExercise> addUserExercise(@Body UserExercise exercise);
    @DELETE("/api/exercises/user/{id}")
    Call<Void> deleteUserExercise(@Path("id") Long id);
    @PUT("/api/exercises/user")
    Call<UserExercise> updateUserExercise(@Body UserExercise exercise);

    @PUT("api/users/{userId}")
    Call<User> updateUser(@Path("userId") Long userId, @Body User user);


    @GET("api/articles")
    Call<List<Article>> getArticles();

    @GET("api/articles/category/{category}")
    Call<List<Article>> getArticlesByCategory(@Path("category") String category);

    @GET("api/articles/{id}")
    Call<Article> getArticle(@Path("id") Long id);

    // 🔹 POST: создаём статью + заголовок с ролью
    @POST("api/articles")
    Call<Article> createArticle(@Body Article article, @Header("X-User-Role") String role);

    // 🔹 PUT: обновляем статью + заголовок с ролью
    @PUT("api/articles/{id}")
    Call<Article> updateArticle(@Path("id") Long id, @Body Article article, @Header("X-User-Role") String role);

    // 🔹 DELETE: удаляем статью + заголовок с ролью
    @DELETE("api/articles/{id}")
    Call<Void> deleteArticle(@Path("id") Long id, @Header("X-User-Role") String role);
    // ApiService.java
    @GET("api/records/user/{userId}")
    Call<List<DailyRecord>> getUserRecords(@Path("userId") long userId);

    // Добавь методы для тренировок
    @POST("/api/workouts")
    Call<WorkoutSession> saveWorkout(@Body WorkoutSession session);

    @GET("/api/workouts/last7days")
    Call<List<WorkoutSession>> getWorkoutsLast7Days(@Query("userId") long userId);

}