package com.example.moviecorn.services.DBService.dao_interfaces;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.moviecorn.services.DBService.entities.Booking;

import java.util.List;

@Dao
public interface BookingDao {
    @Query("SELECT * FROM bookings")
    List<Booking> getAllBookings();

    @Insert
    void insertBooking(Booking booking);

//    @Delete
//    void deleteBooking(Booking booking);

//    @Query("SELECT seatNumber FROM bookings WHERE movieId = :movieId")
//    List<String> getBookedSeatsForMovie(int movieId);
}
