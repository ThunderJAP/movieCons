package com.example.moviecorn.views.booking_history;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import androidx.room.Room;

import com.example.moviecorn.R;
import com.example.moviecorn.services.DBService.DatabaseService;
import com.example.moviecorn.services.DBService.entities.Booking;
import com.example.moviecorn.services.DBService.entities.Movies;

import java.util.ArrayList;
import java.util.List;

public class BookingHistoryActivity extends AppCompatActivity implements BookingAdapter.OnBookingCancelListener {

    RecyclerView recyclerViewBookings;
    BookingAdapter bookingAdapter;
    DatabaseService db;

    List<Booking> bookingList;
    List<BookingDisplay> bookingDisplayList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookings);

        recyclerViewBookings = findViewById(R.id.recyclerViewBookings);
        recyclerViewBookings.setLayoutManager(new LinearLayoutManager(this));

        db = Room.databaseBuilder(getApplicationContext(),
                        DatabaseService.class, "movie-db")
                .allowMainThreadQueries()
                .build();

        loadBookings();
    }

    private void loadBookings() {
        bookingList = db.bookingDao().getAllBookings();

        // Prepare a display list combining booking and movie info
        bookingDisplayList = new ArrayList<>();
        for (Booking booking : bookingList) {
            Movies movie = db.movieDao().getMovieById(booking.movieId);
            if (movie != null) {
                bookingDisplayList.add(new BookingDisplay(booking, movie));
            }
        }

        bookingAdapter = new BookingAdapter(bookingDisplayList, this);
        recyclerViewBookings.setAdapter(bookingAdapter);
    }

    @Override
    public void onBookingCancel(BookingDisplay bookingDisplay) {
        // Delete booking from DB
//        db.bookingDao().deleteBooking(bookingDisplay.booking);
        Toast.makeText(this, "Booking cancelled", Toast.LENGTH_SHORT).show();
        loadBookings(); // Reload updated bookings
    }

    // Helper class to combine booking + movie details for display
    public static class BookingDisplay {
        public Booking booking;
        public Movies movie;

        public BookingDisplay(Booking booking, Movies movie) {
            this.booking = booking;
            this.movie = movie;
        }
    }
}
