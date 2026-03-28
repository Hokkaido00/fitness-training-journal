package com.example.fitnessapp.model;

import java.io.Serializable;

public class Article implements Serializable {
    private Long id;
    private String title;
    private String excerpt;
    private String content;
    private String imageUrl;
    private String author;           // ← возможно, это дублирует authorName
    private String publishedDate;
    private int readTimeMinutes;
    private String category;



    private Boolean isPublished;
    private Long adminId;
    private String authorName;


    public Article() {}

    public Article(Long id, String title, String excerpt, String imageUrl,
                   String author, String publishedDate, int readTimeMinutes, String category) {
        this.id = id;
        this.title = title;
        this.excerpt = excerpt;
        this.imageUrl = imageUrl;
        this.author = author;
        this.publishedDate = publishedDate;
        this.readTimeMinutes = readTimeMinutes;
        this.category = category;
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getExcerpt() { return excerpt; }
    public void setExcerpt(String excerpt) { this.excerpt = excerpt; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getPublishedDate() { return publishedDate; }
    public void setPublishedDate(String publishedDate) { this.publishedDate = publishedDate; }

    public int getReadTimeMinutes() { return readTimeMinutes; }
    public void setReadTimeMinutes(int readTimeMinutes) { this.readTimeMinutes = readTimeMinutes; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }


    public Boolean getIsPublished() { return isPublished; }
    public void setIsPublished(Boolean published) { isPublished = published; }

    public Long getAdminId() { return adminId; }
    public void setAdminId(Long adminId) { this.adminId = adminId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
}