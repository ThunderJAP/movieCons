package com.example.moviecorn.services.DBService.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "bookings")
public class Booking {
    @PrimaryKey(autoGenerate = true)
    public int bookingId;

    public int customerId;
    public String movieId;
    public String seatNumber;
    public String date;
    public int amount;

    public Booking(int customerId, String movieId, String seatNumber, String date,int amount) {
        this.customerId = customerId;
        this.movieId = movieId;
        this.seatNumber = seatNumber;
        this.date = date;
        this.amount=amount;
    }

    public Booking() {

    }
}
