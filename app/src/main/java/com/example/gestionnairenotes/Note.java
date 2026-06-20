package com.example.gestionnairenotes;

public class Note {
    private int id;
    private String title;
    private String content;
    private String color;
    private String date;
    private boolean favorite;

    public Note() {
    }

    public Note(int id, String title, String content, String color, String date, boolean favorite) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.color = color;
        this.date = date;
        this.favorite = favorite;
    }

    public Note(String title, String content, String color, String date, boolean favorite) {
        this.title = title;
        this.content = content;
        this.color = color;
        this.date = date;
        this.favorite = favorite;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }


    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }


    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }


    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }


    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }
}