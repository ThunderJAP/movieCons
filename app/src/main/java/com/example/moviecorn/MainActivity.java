package com.example.moviecorn;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import com.example.moviecorn.services.DBService.DatabaseService;
import com.example.moviecorn.services.DBService.entities.Movies;
import com.example.moviecorn.views.auth.LoginActivity;
import com.example.moviecorn.views.booking.BookingActivity;
import com.example.moviecorn.views.movie.MovieAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    MovieAdapter adapter;
    EditText editTextSearch;
    DatabaseService db;
    FirebaseFirestore firestore;
    Executor executor = Executors.newSingleThreadExecutor();
    private FirebaseAuth mAuth;
    private FloatingActionButton fabLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // must contain recyclerViewMovies & editTextSearch

        recyclerView = findViewById(R.id.recyclerViewMovies);
        editTextSearch = findViewById(R.id.editTextSearch);


        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // initialize Firestore
        firestore = FirebaseFirestore.getInstance();

        // initialize Room (DatabaseService)
        db = Room.databaseBuilder(getApplicationContext(),
                        DatabaseService.class, "movie-db")
                .fallbackToDestructiveMigration()
                .build();

        // 1) Try to fetch from Firestore and update local DB
        fetchFromFirestoreAndSaveLocal();

//        // 2) Load from local DB (if network fails)
//        loadFromLocalDbAndDisplay();


        FloatingActionButton fabLogout = findViewById(R.id.fabLogout);
        fabLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void fetchFromFirestoreAndSaveLocal() {
        firestore.collection("movies")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Movies> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String movieID = doc.getString("movieId");
                        String title = doc.getString("title");
                        String genre = doc.getString("genre");
                        String duration = doc.getString("duration");
                        String description = doc.getString("description");
                        String ticketPrice = doc.getString("price");


                        Movies m = new Movies( movieID,title, genre, duration,description,ticketPrice);
                        list.add(m);
                    }

                    // Save to Room on background thread
                    executor.execute(() -> {
                        db.movieDao().deleteAll();
                        if (!list.isEmpty()) {
                            db.movieDao().insertMovie(list);
                        }
                        // After saving, refresh UI on main thread
                        runOnUiThread(this::loadFromLocalDbAndDisplay);
                    });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Failed to fetch remote movies: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void loadFromLocalDbAndDisplay() {
        executor.execute(() -> {
            List<Movies> localMovies = db.movieDao().getAllMovies();
            runOnUiThread(() -> {
                if (adapter == null) {
                    adapter = new MovieAdapter(MainActivity.this, localMovies);
                    recyclerView.setAdapter(adapter);

                    adapter.setOnItemClickListener(movie -> {
                        Intent intent = new Intent(MainActivity.this, BookingActivity.class);
                        intent.putExtra("movie", movie);
                        startActivity(intent);
                    });

                    editTextSearch.addTextChangedListener(new TextWatcher() {
                        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                            if (adapter != null) adapter.getFilter().filter(s);
                        }
                        @Override public void afterTextChanged(Editable s) {}
                    });

                } else {
                    // update adapter's list by creating a new adapter or exposing an update method
                    adapter = new MovieAdapter(MainActivity.this, localMovies);
                    recyclerView.setAdapter(adapter);
                    adapter.setOnItemClickListener(movie -> {
                        Intent intent = new Intent(MainActivity.this, BookingActivity.class);
                        intent.putExtra("movie", movie);
                        startActivity(intent);
                    });
                }
            });
        });
    }
}
