package com.example.fitnessapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fitnessapp.model.CustomFood;
import com.example.fitnessapp.model.CustomFoodRequest;
import com.example.fitnessapp.model.PendingFood;

import java.io.InputStream;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AddCustomFoodActivity extends AppCompatActivity {

    private ImageView ivPreview;
    private Uri selectedImageUri;
    private static final int REQUEST_IMAGE = 100;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_custom_food);

        EditText etName = findViewById(R.id.etName);
        EditText etCalories = findViewById(R.id.etCalories);
        EditText etProtein = findViewById(R.id.etProtein);
        EditText etFat = findViewById(R.id.etFat);
        EditText etCarbs = findViewById(R.id.etCarbs);
        Button btnSave = findViewById(R.id.btnSave);
        ivPreview = findViewById(R.id.ivPreview);
        Button btnUpload = findViewById(R.id.btnUpload);

        btnUpload.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, REQUEST_IMAGE);
        });

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Введите название", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int calories = Integer.parseInt(etCalories.getText().toString());
                int protein = parseOptional(etProtein.getText().toString());
                int fat = parseOptional(etFat.getText().toString());
                int carbs = parseOptional(etCarbs.getText().toString());

                // Конвертируем изображение в Base64
                String base64Image = null;
                if (selectedImageUri != null) {
                    base64Image = convertImageToBase64(selectedImageUri);
                }

                CustomFoodRequest request = new CustomFoodRequest(name, calories, protein, fat, carbs);
                request.setImageBase64(base64Image); // ← добавляем изображение

                Retrofit retrofit = new Retrofit.Builder()
                        // Пример того, как должно быть:
                        .baseUrl("http://10.0.2.2:8080/")
                        .addConverterFactory(GsonConverterFactory.create())
                        .build();
                ApiService api = retrofit.create(ApiService.class);

                api.submitPendingFood(request).enqueue(new Callback<PendingFood>() {
                    @Override
                    public void onResponse(Call<PendingFood> call, Response<PendingFood> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(AddCustomFoodActivity.this,
                                    "Блюдо отправлено на модерацию!",
                                    Toast.LENGTH_LONG
                            ).show();
                            finish();
                        } else {
                            Toast.makeText(AddCustomFoodActivity.this, "Ошибка отправки", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<PendingFood> call, Throwable t) {
                        Toast.makeText(AddCustomFoodActivity.this, "Нет связи с сервером", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (NumberFormatException e) {
                Toast.makeText(this, "Введите корректные числа", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            ivPreview.setImageURI(selectedImageUri);
        }
    }

    // 🔥 Конвертация изображения в Base64
    private String convertImageToBase64(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            byte[] bytes = inputStream.readAllBytes();
            return "image/jpeg;base64," + Base64.encodeToString(bytes, Base64.DEFAULT);
        } catch (Exception e) {
            return null;
        }
    }

    private int parseOptional(String str) {
        return str.isEmpty() ? 0 : Integer.parseInt(str);
    }
}