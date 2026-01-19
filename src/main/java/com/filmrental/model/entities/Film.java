package com.filmrental.model.entities;

public class Film {
    private int filmId;
    private String title;
    private String genre;
    private int year;
    private double rentalPrice;
    private String annotation;

    public Film() {}

    public Film(int filmId, String title, String genre, int year, double rentalPrice, String annotation) {
        this.filmId = filmId;
        this.title = title;
        this.genre = genre;
        this.year = year;
        this.rentalPrice = rentalPrice;
        this.annotation = annotation;
    }

    // Getters and Setters
    public int getFilmId() { return filmId; }
    public void setFilmId(int filmId) { this.filmId = filmId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public double getRentalPrice() { return rentalPrice; }
    public void setRentalPrice(double rentalPrice) { this.rentalPrice = rentalPrice; }

    public String getAnnotation() { return annotation; }
    public void setAnnotation(String annotation) { this.annotation = annotation; }
}