package com.example.moviecorn.services.DBService;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.moviecorn.services.DBService.dao_interfaces.BookingDao;
import com.example.moviecorn.services.DBService.dao_interfaces.CustomerDao;
import com.example.moviecorn.services.DBService.dao_interfaces.MovieDao;
import com.example.moviecorn.services.DBService.dao_interfaces.UserDao;
import com.example.moviecorn.services.DBService.entities.Booking;
import com.example.moviecorn.services.DBService.entities.Customer;
import com.example.moviecorn.services.DBService.entities.Movies;
import com.example.moviecorn.services.DBService.entities.User;

@Database(entities = {User.class,Movies.class, Customer.class, Booking.class}, version = 3)
public abstract class DatabaseService extends RoomDatabase {
    public abstract UserDao userDao();
    public abstract MovieDao movieDao();
    public abstract CustomerDao customerDao();
    public abstract BookingDao bookingDao();
}
