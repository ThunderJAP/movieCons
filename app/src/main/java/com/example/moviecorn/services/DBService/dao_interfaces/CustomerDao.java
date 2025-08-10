package com.example.moviecorn.services.DBService.dao_interfaces;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.moviecorn.services.DBService.entities.Customer;

@Dao
public interface CustomerDao {
    @Insert
    long insertCustomer(Customer customer);

    @Query("SELECT * FROM customers WHERE email = :email")
    Customer getCustomerByEmail(String email);
}
