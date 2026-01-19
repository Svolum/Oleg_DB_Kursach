package com.filmrental.model.entities;

public class Director {
    private int directorId;
    private String directorName;
    private String directorMiddlename;
    private String directorLastname;

    public Director() {}

    public Director(int directorId, String directorName, String directorMiddlename, String directorLastname) {
        this.directorId = directorId;
        this.directorName = directorName;
        this.directorMiddlename = directorMiddlename;
        this.directorLastname = directorLastname;
    }

    // Getters and Setters
    public int getDirectorId() { return directorId; }
    public void setDirectorId(int directorId) { this.directorId = directorId; }

    public String getDirectorName() { return directorName; }
    public void setDirectorName(String directorName) { this.directorName = directorName; }

    public String getDirectorMiddlename() { return directorMiddlename; }
    public void setDirectorMiddlename(String directorMiddlename) { this.directorMiddlename = directorMiddlename; }

    public String getDirectorLastname() { return directorLastname; }
    public void setDirectorLastname(String directorLastname) { this.directorLastname = directorLastname; }
}