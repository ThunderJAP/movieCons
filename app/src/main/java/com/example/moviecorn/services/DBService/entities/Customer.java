package com.example.moviecorn.services.DBService.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "customers")
public class Customer{
    @PrimaryKey(autoGenerate = true)
    public int customerId;

    public String name;
    public String email;

    public Customer(String name, String email) {
        this.name = name;
        this.email = email;
    }
}
