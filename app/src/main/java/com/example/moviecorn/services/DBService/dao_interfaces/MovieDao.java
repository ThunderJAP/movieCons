package com.example.moviecorn.services.DBService.dao_interfaces;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.moviecorn.services.DBService.entities.Movies;

import java.util.List;

@Dao
public interface MovieDao {
    @Query("SELECT * FROM movies")
    List<Movies> getAllMovies();

    @Insert
    void insertMovie(List<Movies> movie);

    @Delete
    void deleteMovie(Movies movie);

    @Query("SELECT * FROM movies WHERE movieId = :movieId LIMIT 1")
    Movies getMovieById(String movieId);

    @Insert
    long insert(Movies movie);

    @Query("DELETE FROM movies")
    void deleteAll();
}
