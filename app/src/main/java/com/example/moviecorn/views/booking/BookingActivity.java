package com.example.moviecorn.views.booking;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

import com.example.moviecorn.R;
import com.example.moviecorn.services.DBService.DatabaseService;
import com.example.moviecorn.services.DBService.entities.Booking;
import com.example.moviecorn.services.DBService.entities.Customer;
import com.example.moviecorn.services.DBService.entities.Movies;
import com.example.moviecorn.views.components.LoadingDialog;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookingActivity extends AppCompatActivity {

    ImageView imageViewPoster;
    TextView textViewTitle, textViewGenre, textViewDuration, textViewMovieDescription, textViewMovieTicketPrice,textViewTotalPrice;
    EditText editTextName, editTextEmail;
    DatePicker datePickerBooking;
    Button buttonConfirm, buttonBookingSeats;

    DatabaseService db;
    Movies selectedMovie;
    String[] selectedSeatsArray; // store selected seats from dialog
    FirebaseFirestore firestore;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        // Init Firebase
        firestore = FirebaseFirestore.getInstance();

        // Init views
        imageViewPoster = findViewById(R.id.imageViewMoviePoster);
        textViewTitle = findViewById(R.id.textViewMovieTitle);
        textViewGenre = findViewById(R.id.textViewMovieGenre);
        textViewDuration = findViewById(R.id.textViewMovieDuration);
        textViewMovieDescription = findViewById(R.id.textViewMovieDescription);
        textViewMovieTicketPrice = findViewById(R.id.textViewMovieTicketPrice);
        buttonBookingSeats = findViewById(R.id.buttonBookingSeats);
        textViewTotalPrice =findViewById(R.id.textViewTotalPrice);

        editTextName = findViewById(R.id.editTextCustomerName);
        editTextEmail = findViewById(R.id.editTextCustomerEmail);
        datePickerBooking = findViewById(R.id.datePickerBooking);
        buttonConfirm = findViewById(R.id.buttonConfirmBooking);

        LoadingDialog loadingDialog = new LoadingDialog(this);

        // Initialize Room DB
        db = Room.databaseBuilder(getApplicationContext(),
                        DatabaseService.class, "movie-db")
                .allowMainThreadQueries()  // use background thread in production!
                .build();

        // Get movie from Intent
        selectedMovie = getIntent().getParcelableExtra("movie");

        if (selectedMovie == null) {
            Toast.makeText(this, "No movie selected!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Show movie details
        textViewTitle.setText(selectedMovie.title);
        textViewGenre.setText("Genre: " + selectedMovie.genre);
        textViewDuration.setText("Duration: " + selectedMovie.duration);
        textViewMovieDescription.setText("Description: " + selectedMovie.description);
        textViewMovieTicketPrice.setText("Price: Per person " + selectedMovie.ticketPrice);
        imageViewPoster.setImageResource(android.R.drawable.ic_menu_report_image); // Placeholder

        // Set minimum date to today for DatePicker
        datePickerBooking.setMinDate(System.currentTimeMillis() - 1000);

        // Button actions
        buttonConfirm.setOnClickListener(v -> confirmBooking(loadingDialog ));
        buttonBookingSeats.setOnClickListener(v -> loadBookedSeatsFromFirebase());
    }

    private void loadBookedSeatsFromFirebase() {
        int day = datePickerBooking.getDayOfMonth();
        int month = datePickerBooking.getMonth() + 1;
        int year = datePickerBooking.getYear();
        String dateKey = year + String.format("%02d%02d", month, day); // e.g., 20250810

        firestore.collection("bookings")
                .whereEqualTo("movieId", selectedMovie.movieId)
                .whereEqualTo("date", dateKey)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<String> bookedSeats = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        if (doc.contains("seats")) {
                            bookedSeats.addAll((List<String>) doc.get("seats"));
                        }
                    }
                    showSeatDialog(bookedSeats); // Pass booked seats to UI
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error loading booked seats", Toast.LENGTH_SHORT).show();
                    showSeatDialog(new ArrayList<>()); // Show dialog with all seats available
                });

    }

    private void showSeatDialog(List<String> bookedSeats) {
        // Generate seat list A-E, 1-20
        List<String> allSeats = new ArrayList<>();
        for (char r = 'A'; r <= 'E'; r++) {
            for (int num = 1; num <= 20; num++) {
                allSeats.add(r + String.valueOf(num));
            }
        }

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_select_seats, null);
        GridView gridSeats = dialogView.findViewById(R.id.gridSeats);
        Button buttonSelectSeats = dialogView.findViewById(R.id.buttonSelectSeats);

        SeatAdapter adapter = new SeatAdapter(this, allSeats, bookedSeats);
        gridSeats.setAdapter(adapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        buttonSelectSeats.setOnClickListener(v -> {
            List<String> selectedSeats = adapter.getSelectedSeats();
            if (selectedSeats.isEmpty()) {
                Toast.makeText(this, "Please select at least one seat", Toast.LENGTH_SHORT).show();
                return;
            }
            selectedSeatsArray = selectedSeats.toArray(new String[0]);
            int pricePerSeat = Integer.parseInt(selectedMovie.ticketPrice);
            int totalPrice = pricePerSeat * selectedSeatsArray.length;
            textViewTotalPrice.setText("Total Price : " + totalPrice +".00");
            dialog.dismiss();
        });

        dialog.show();

    }

    private void confirmBooking(LoadingDialog loadingDialog ) {
        loadingDialog.startLoading();
        String name = editTextName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();

        if (name.isEmpty()) {
            editTextName.setError("Enter your name");
            loadingDialog.stopLoading();
            return;
        }
        if (email.isEmpty()) {
            editTextEmail.setError("Enter your email");
            loadingDialog.stopLoading();
            return;
        }
        if (selectedSeatsArray == null || selectedSeatsArray.length == 0) {
            Toast.makeText(this, "Please select seats first", Toast.LENGTH_SHORT).show();
            loadingDialog.stopLoading();
            return;
        }

        // Get selected date
        int day = datePickerBooking.getDayOfMonth();
        int month = datePickerBooking.getMonth() + 1;
        int year = datePickerBooking.getYear();
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month - 1, day);
        String bookingDateMillis = String.valueOf(calendar.getTimeInMillis());

        // Check if customer exists in local DB
        Customer customer = db.customerDao().getCustomerByEmail(email);
        if (customer == null) {
            customer = new Customer(name, email);
            long customerId = db.customerDao().insertCustomer(customer);
            customer.customerId = (int) customerId;
        }

        // Save to local Room DB
        Booking booking = new Booking();
        booking.movieId = selectedMovie.movieId;
        booking.customerId = customer.customerId;
        booking.date = bookingDateMillis;
        booking.seatNumber = TextUtils.join(", ", selectedSeatsArray);
        int price = Integer.parseInt(selectedMovie.ticketPrice);
        booking.amount = price * selectedSeatsArray.length;
        db.bookingDao().insertBooking(booking);

        // Save to Firebase
        String dateKey = year + String.format("%02d%02d", month, day);
        String bookingDocId = selectedMovie.movieId + "_" + dateKey;
        List<String> seatsToSave = new ArrayList<>();
        for (String seat : selectedSeatsArray) seatsToSave.add(seat);


        Map<String, Object> bookingDoc = new HashMap<>();
        bookingDoc.put("movieId", selectedMovie.movieId);
        bookingDoc.put("date", dateKey);
        bookingDoc.put("customerName", name);
        bookingDoc.put("customerEmail", email);
        bookingDoc.put("seats", seatsToSave);
        bookingDoc.put("totalAmount", price * seatsToSave.size());

        firestore.collection("bookings").add(bookingDoc).addOnSuccessListener(aVoid -> {
            loadingDialog.stopLoading();
            Toast.makeText(this, "Booking confirmed and saved", Toast.LENGTH_SHORT).show();
            finish();
        }).addOnFailureListener(e -> {
            loadingDialog.stopLoading();
            Toast.makeText(this, "Failed to save booking", Toast.LENGTH_SHORT).show();
        });
    }
}
