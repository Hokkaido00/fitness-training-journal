package com.example.fitnessapp;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.fitnessapp.model.Article;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import java.util.List;

public class ArticleAdapter extends RecyclerView.Adapter<ArticleAdapter.ArticleViewHolder> {

    private List<Article> articles;
    private OnArticleClickListener clickListener;
    private OnArticleEditListener editListener;
    private OnArticleDeleteListener deleteListener;  // ← ДОБАВИТЬ
    private boolean isAdmin;
    private long currentUserId;

    // 🔹 Интерфейсы
    public interface OnArticleClickListener {
        void onArticleClick(Article article);
    }

    public interface OnArticleEditListener {
        void onArticleEdit(Article article);
    }

    public interface OnArticleDeleteListener {  // ← ДОБАВИТЬ
        void onArticleDelete(Article article);
    }

    // 🔹 Конструктор с deleteListener
    public ArticleAdapter(List<Article> articles, boolean isAdmin, long currentUserId,
                          OnArticleClickListener clickListener,
                          OnArticleEditListener editListener,
                          OnArticleDeleteListener deleteListener) {  // ← новый параметр
        this.articles = articles;
        this.isAdmin = isAdmin;
        this.currentUserId = currentUserId;
        this.clickListener = clickListener;
        this.editListener = editListener;
        this.deleteListener = deleteListener;  // ← НЕ ЗАБУДЬ ПРИСВОИТЬ!
    }

    @NonNull
    @Override
    public ArticleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_article, parent, false);
        return new ArticleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ArticleViewHolder holder, int position) {
        Article article = articles.get(position);


        holder.textCategory.setText(article.getCategory());
        holder.textTitle.setText(article.getTitle());
        holder.textExcerpt.setText(article.getExcerpt());
        holder.textAuthor.setText(article.getAuthor());
        holder.textDate.setText(article.getPublishedDate());
        holder.textReadTime.setText(article.getReadTimeMinutes() + " мин");


        // Изображение
        if (article.getImageUrl() != null && !article.getImageUrl().isEmpty()) {
            holder.imageArticle.setVisibility(View.VISIBLE);
            Glide.with(holder.itemView.getContext())
                    .load(article.getImageUrl())
                    .placeholder(R.drawable.ic_default_article)
                    .into(holder.imageArticle);
        } else {
            holder.imageArticle.setVisibility(View.GONE);
        }
        String author = article.getAuthorName();
        if (author == null || author.isEmpty()) {
            author = article.getAuthor();
        }
        if (author == null || author.isEmpty()) {
            author = "Администратор"; // Заглушка
        }
        holder.textAuthor.setText(author);

        // 🔹 ИСПРАВЛЕНИЕ 2: Дата (форматируем из ISO в читаемый вид)
        String rawDate = article.getPublishedDate();
        if (rawDate != null && !rawDate.isEmpty()) {
            try {
                // Парсим строку вида "2026-03-12T11:06:23..."
                LocalDateTime dateTime = LocalDateTime.parse(rawDate);
                // Форматируем в "12 мар 2026"
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMM yyyy", new Locale("ru"));
                holder.textDate.setText(dateTime.format(formatter));
            } catch (Exception e) {
                // Если формат странный, показываем как есть или обрезанную версию
                holder.textDate.setText(rawDate.substring(0, 10));
            }
        } else {
            holder.textDate.setText("Неизвестно");
        }
        holder.textReadTime.setText(article.getReadTimeMinutes() + " мин");


        // 3. adminId совпадает с currentUserId (важно: сравнивай Long с Long!)
        if (isAdmin && article.getAdminId() != null && article.getAdminId().equals(currentUserId)) {
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.VISIBLE);

            // Редактирование
            holder.btnEdit.setOnClickListener(v -> {
                if (editListener != null) editListener.onArticleEdit(article);
            });

            // Удаление с подтверждением
            holder.btnDelete.setOnClickListener(v -> {
                if (deleteListener != null) {
                    new AlertDialog.Builder(holder.itemView.getContext())
                            .setTitle("Удалить статью?")
                            .setMessage("Вы точно хотите удалить \"" + article.getTitle() + "\"?\nЭто действие нельзя отменить.")
                            .setPositiveButton("Удалить", (d, w) -> deleteListener.onArticleDelete(article))
                            .setNegativeButton("Отмена", null)
                            .show();
                }
            });
        } else {
            // Скрываем, если не админ или статья не его
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
        }
        Log.d("DEBUG", "📰 Article: title='" + article.getTitle() +
                "', isAdmin=" + isAdmin +
                ", article.adminId=" + article.getAdminId() +
                ", currentUserId=" + currentUserId +
                ", match=" + (article.getAdminId() != null && article.getAdminId().equals(currentUserId)));
        // Клик по карточке
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onArticleClick(article);
        });
    }

    @Override
    public int getItemCount() {
        return articles.size();
    }

    public void updateArticles(List<Article> newArticles) {
        articles = newArticles;
        notifyDataSetChanged();
    }

    // 🔹 ViewHolder
    static class ArticleViewHolder extends RecyclerView.ViewHolder {
        TextView textCategory, textTitle, textExcerpt, textAuthor, textDate, textReadTime;
        ImageView imageArticle;
        ImageButton btnEdit, btnDelete;  // ← Объявления

        ArticleViewHolder(@NonNull View itemView) {
            super(itemView);
            textCategory = itemView.findViewById(R.id.textCategory);
            textTitle = itemView.findViewById(R.id.textTitle);
            textExcerpt = itemView.findViewById(R.id.textExcerpt);
            textAuthor = itemView.findViewById(R.id.textAuthor);
            textDate = itemView.findViewById(R.id.textDate);
            textReadTime = itemView.findViewById(R.id.textReadTime);
            imageArticle = itemView.findViewById(R.id.imageArticle);

            // 🔹 ВАЖНО: точные совпадения с XML!
            btnEdit = itemView.findViewById(R.id.btnEditArticle);    // ← как в XML
            btnDelete = itemView.findViewById(R.id.btnDeleteArticle); // ← как в XML
        }
    }
}