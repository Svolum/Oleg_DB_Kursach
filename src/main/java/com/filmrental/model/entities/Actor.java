package com.filmrental.model.entities;

public class Actor {
    private int actorId;
    private String actorName;
    private String actorMiddlename;
    private String actorLastname;

    public Actor() {}

    public Actor(int actorId, String actorName, String actorMiddlename, String actorLastname) {
        this.actorId = actorId;
        this.actorName = actorName;
        this.actorMiddlename = actorMiddlename;
        this.actorLastname = actorLastname;
    }

    // Getters and Setters
    public int getActorId() { return actorId; }
    public void setActorId(int actorId) { this.actorId = actorId; }

    public String getActorName() { return actorName; }
    public void setActorName(String actorName) { this.actorName = actorName; }

    public String getActorMiddlename() { return actorMiddlename; }
    public void setActorMiddlename(String actorMiddlename) { this.actorMiddlename = actorMiddlename; }

    public String getActorLastname() { return actorLastname; }
    public void setActorLastname(String actorLastname) { this.actorLastname = actorLastname; }
}