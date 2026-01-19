package com.filmrental.model.entities;

public class Cast {
    private int castId;
    private int filmId;
    private int actorId;
    private boolean mainRole;

    public Cast() {}

    public Cast(int castId, int filmId, int actorId, boolean mainRole) {
        this.castId = castId;
        this.filmId = filmId;
        this.actorId = actorId;
        this.mainRole = mainRole;
    }

    // Getters and Setters
    public int getCastId() { return castId; }
    public void setCastId(int castId) { this.castId = castId; }

    public int getFilmId() { return filmId; }
    public void setFilmId(int filmId) { this.filmId = filmId; }

    public int getActorId() { return actorId; }
    public void setActorId(int actorId) { this.actorId = actorId; }

    public boolean isMainRole() { return mainRole; }
    public void setMainRole(boolean mainRole) { this.mainRole = mainRole; }
}