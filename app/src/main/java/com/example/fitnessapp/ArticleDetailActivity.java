package com.example.fitnessapp;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.fitnessapp.model.Article;

public class ArticleDetailActivity extends AppCompatActivity {

    private TextView textCategory, textTitle, textAuthor, textDate, textReadTime;
    private TextView textExcerpt, textContent;
    private ImageView imageArticle;
    private Article article;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_article_detail);

        initViews();
        loadArticle();
    }

    private void initViews() {
        textCategory = findViewById(R.id.textCategory);
        textTitle = findViewById(R.id.textTitle);
        textAuthor = findViewById(R.id.textAuthor);
        textDate = findViewById(R.id.textDate);
        textReadTime = findViewById(R.id.textReadTime);
        textExcerpt = findViewById(R.id.textExcerpt);
        textContent = findViewById(R.id.textContent);
        imageArticle = findViewById(R.id.imageArticle);

        // Кнопка Назад
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadArticle() {
        article = (Article) getIntent().getSerializableExtra("article");

        if (article == null) {
            Toast.makeText(this, "Ошибка загрузки статьи", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Заполняем данные
        textCategory.setText(article.getCategory());
        textTitle.setText(article.getTitle());
        textAuthor.setText(article.getAuthor());
        textDate.setText(article.getPublishedDate());
        textReadTime.setText(article.getReadTimeMinutes() + " мин чтения");
        textExcerpt.setText(article.getExcerpt());

        // Форматируем текст (заменяем \n на переносы строк)
        String content = article.getContent();
        if (content != null) {
            content = content.replace("\\n", "\n\n");
            textContent.setText(content);
        }

        // Загружаем изображение (если есть)
        if (article.getImageUrl() != null && !article.getImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(article.getImageUrl())
                    .placeholder(R.drawable.ic_default_article)
                    .error(R.drawable.ic_default_article)
                    .into(imageArticle);
        } else {
            imageArticle.setImageResource(R.drawable.ic_default_article);
        }
    }
}