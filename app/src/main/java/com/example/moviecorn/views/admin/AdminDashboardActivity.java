package com.example.moviecorn.views.admin;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

import com.example.moviecorn.R;
import com.example.moviecorn.services.DBService.DatabaseService;
import com.example.moviecorn.services.DBService.entities.Movies;
import com.example.moviecorn.views.auth.LoginActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


public class AdminDashboardActivity extends AppCompatActivity {

    EditText etMovieTitle, etMovieDesc, etMoviePrice,etMovieGenre,etMovieDuration;
    Button btnUploadMovie;
    FloatingActionButton fabLogout;
    FirebaseAuth mAuth;
    FirebaseFirestore db;
    DatabaseService localDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        etMovieTitle = findViewById(R.id.etMovieTitle);
        etMovieDesc = findViewById(R.id.etMovieDesc);
        etMoviePrice = findViewById(R.id.etMoviePrice);
        etMovieDuration = findViewById(R.id.etMovieDuration);
        etMovieGenre =findViewById(R.id.etMovieGenre);

        btnUploadMovie = findViewById(R.id.btnUploadMovie);
        fabLogout = findViewById(R.id.fabLogout);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // initialize Room (DatabaseService)
        localDB = Room.databaseBuilder(getApplicationContext(),
                        DatabaseService.class, "movie-db")
                .fallbackToDestructiveMigration()
                .build();

        btnUploadMovie.setOnClickListener(v -> uploadMovie());

        etMovieDuration.setOnClickListener(v -> openTimeRangePicker());

        fabLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(AdminDashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // clears backstack
            startActivity(intent);
        });
    }

    private void uploadMovie() {
        String title = etMovieTitle.getText().toString().trim();
        String desc = etMovieDesc.getText().toString().trim();
        String price = etMoviePrice.getText().toString().trim();
        String duration = etMovieDuration.getText().toString().trim();
        String genre = etMovieGenre.getText().toString().trim();

        if (title.isEmpty() || desc.isEmpty() || price.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }


        Map<String, Object> movie = new HashMap<>();
        movie.put("movieId", generateRandomMovieId());
        movie.put("title", title);
        movie.put("description", desc);
        movie.put("price", price);
        movie.put("duration",duration);
        movie.put("genre",genre);

        db.collection("movies").add(movie)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Movie Added!", Toast.LENGTH_SHORT).show();
                    clearInputs();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void openTimeRangePicker() {
        final int[] startHour = new int[1];
        final int[] startMinute = new int[1];

        TimePickerDialog startTimePicker = new TimePickerDialog(this,
                (TimePicker view, int hourOfDay, int minute) -> {
                    startHour[0] = hourOfDay;
                    startMinute[0] = minute;

                    openEndTimePicker(startHour[0], startMinute[0]);

                }, 12, 0, true);

        startTimePicker.setTitle("Select Start Time");
        startTimePicker.show();
    }

    private void openEndTimePicker(int startHour, int startMinute) {
        TimePickerDialog endTimePicker = new TimePickerDialog(this,
                (TimePicker view, int endHour, int endMinute) -> {
                    // Validate end time is after start time
                    if (endHour < startHour || (endHour == startHour && endMinute <= startMinute)) {
                        Toast.makeText(this, "End time must be after start time", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Calculate difference
                    int diffHour = endHour - startHour;
                    int diffMinute = endMinute - startMinute;

                    if (diffMinute < 0) {
                        diffMinute += 60;
                        diffHour -= 1;
                    }

                    String durationText = "";
                    if (diffHour > 0) {
                        durationText += diffHour + "h ";
                    }
                    durationText += diffMinute + "min";

                    etMovieDuration.setText(durationText.trim());

                }, startHour, startMinute, true);

        endTimePicker.setTitle("Select End Time");
        endTimePicker.show();
    }


    private void clearInputs() {
        etMovieTitle.setText("");
        etMovieDesc.setText("");
        etMoviePrice.setText("");
        etMovieGenre.setText("");
        etMoviePrice.setText("");
        etMovieDuration.setText("");
    }

    public static String generateRandomMovieId() {
        return UUID.randomUUID().toString();
    }

}
