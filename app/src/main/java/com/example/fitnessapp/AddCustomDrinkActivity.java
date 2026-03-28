package com.example.fitnessapp;



import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fitnessapp.model.CustomDrinkRequest;
import com.example.fitnessapp.model.PendingDrink;

import java.io.InputStream;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AddCustomDrinkActivity extends AppCompatActivity {

    private ImageView ivPreview;
    private Uri selectedImageUri;
    private static final int REQUEST_IMAGE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_custom_drink);

        EditText etName = findViewById(R.id.etName);
        EditText etMl = findViewById(R.id.etMl);
        EditText etCalories = findViewById(R.id.etCalories);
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
                int ml = Integer.parseInt(etMl.getText().toString());
                Integer calories = null;
                if (!etCalories.getText().toString().isEmpty()) {
                    calories = Integer.parseInt(etCalories.getText().toString());
                }

                String base64Image = selectedImageUri != null ? convertImageToBase64(selectedImageUri) : null;
                CustomDrinkRequest request = new CustomDrinkRequest(name, ml, calories);
                request.setImageBase64(base64Image);

                Retrofit retrofit = new Retrofit.Builder()
                        // Пример того, как должно быть:
                        .baseUrl("http://10.0.2.2:8080/")
                        .addConverterFactory(GsonConverterFactory.create())
                        .build();
                ApiService api = retrofit.create(ApiService.class);

                api.submitPendingDrink(request).enqueue(new Callback<PendingDrink>() {
                    @Override
                    public void onResponse(Call<PendingDrink> call, Response<PendingDrink> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(AddCustomDrinkActivity.this,
                                    "Напиток отправлен на модерацию!",
                                    Toast.LENGTH_LONG
                            ).show();
                            finish();
                        } else {
                            Toast.makeText(AddCustomDrinkActivity.this, "Ошибка отправки", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<PendingDrink> call, Throwable t) {
                        Log.e("API_ERROR", "Ошибка сети", t); // ← смотрите в Logcat!
                        Toast.makeText(AddCustomDrinkActivity.this, "Нет связи с сервером", Toast.LENGTH_SHORT).show();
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

    private String convertImageToBase64(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            byte[] bytes = inputStream.readAllBytes();
            return "image/jpeg;base64," + Base64.encodeToString(bytes, Base64.DEFAULT);
        } catch (Exception e) {
            return null;
        }
    }
}