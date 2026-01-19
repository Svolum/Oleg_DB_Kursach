package com.filmrental.model.entities;

public class Studio {
    private int studioId;
    private String name;
    private String country;

    public Studio() {}

    public Studio(int studioId, String name, String country) {
        this.studioId = studioId;
        this.name = name;
        this.country = country;
    }

    // Getters and Setters
    public int getStudioId() { return studioId; }
    public void setStudioId(int studioId) { this.studioId = studioId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
}