package com.example.moviecorn.services.DBService.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user")
public class User {
    @PrimaryKey(autoGenerate = true)
    public int userID;

    public String email;
    public String password;
    public String role;

    public User(String email, String password, String role){
        this.email=email;
        this.password=password;
        this.role=role;
    }
}
