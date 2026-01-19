package com.filmrental.model.entities;

import java.time.LocalDate;

public class Rent {
    private int rentId;
    private int filmId;
    private int customerId;
    private LocalDate dateOfIssue;
    private LocalDate returnDate;

    public Rent() {}

    public Rent(int rentId, int filmId, int customerId, LocalDate dateOfIssue, LocalDate returnDate) {
        this.rentId = rentId;
        this.filmId = filmId;
        this.customerId = customerId;
        this.dateOfIssue = dateOfIssue;
        this.returnDate = returnDate;
    }

    // Getters and Setters
    public int getRentId() { return rentId; }
    public void setRentId(int rentId) { this.rentId = rentId; }

    public int getFilmId() { return filmId; }
    public void setFilmId(int filmId) { this.filmId = filmId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public LocalDate getDateOfIssue() { return dateOfIssue; }
    public void setDateOfIssue(LocalDate dateOfIssue) { this.dateOfIssue = dateOfIssue; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
}