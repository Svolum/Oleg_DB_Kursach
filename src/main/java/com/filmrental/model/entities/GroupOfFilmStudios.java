package com.filmrental.model.entities;

public class GroupOfFilmStudios {
    private int groupOfFilmStudiosId;
    private int filmId;
    private int studioId;

    public GroupOfFilmStudios() {}

    public GroupOfFilmStudios(int groupOfFilmStudiosId, int filmId, int studioId) {
        this.groupOfFilmStudiosId = groupOfFilmStudiosId;
        this.filmId = filmId;
        this.studioId = studioId;
    }

    // Getters and Setters
    public int getGroupOfFilmStudiosId() { return groupOfFilmStudiosId; }
    public void setGroupOfFilmStudiosId(int groupOfFilmStudiosId) { this.groupOfFilmStudiosId = groupOfFilmStudiosId; }

    public int getFilmId() { return filmId; }
    public void setFilmId(int filmId) { this.filmId = filmId; }

    public int getStudioId() { return studioId; }
    public void setStudioId(int studioId) { this.studioId = studioId; }
}