package com.filmrental.model.entities;

public class DirectingStaff {
    private int directingStaffId;
    private int filmId;
    private int directorId;

    public DirectingStaff() {}

    public DirectingStaff(int directingStaffId, int filmId, int directorId) {
        this.directingStaffId = directingStaffId;
        this.filmId = filmId;
        this.directorId = directorId;
    }

    // Getters and Setters
    public int getDirectingStaffId() { return directingStaffId; }
    public void setDirectingStaffId(int directingStaffId) { this.directingStaffId = directingStaffId; }

    public int getFilmId() { return filmId; }
    public void setFilmId(int filmId) { this.filmId = filmId; }

    public int getDirectorId() { return directorId; }
    public void setDirectorId(int directorId) { this.directorId = directorId; }
}