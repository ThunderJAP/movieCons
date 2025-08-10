package com.example.moviecorn.views.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.moviecorn.MainActivity;
import com.example.moviecorn.R;
import com.example.moviecorn.views.admin.AdminDashboardActivity;
import com.example.moviecorn.views.booking.BookingActivity;
import com.example.moviecorn.views.components.LoadingDialog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Objects;

public class LoginActivity extends AppCompatActivity {
    EditText etEmail, etPassword;
    Button btnLogin,btnRegister;
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_activity);


        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);


        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        LoadingDialog loadingDialog = new LoadingDialog(this);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            loadingDialog.startLoading();
            String uid = auth.getCurrentUser().getUid();
            db.collection("users").document(uid).get()
                    .addOnSuccessListener(document -> {
                        if (document.exists()) {
                            loadingDialog.stopLoading();
                            String role = document.getString("role");
                            if ("admin".equals(role)) {
                                startActivity(new Intent(this, AdminDashboardActivity.class));
                            } else {
                                startActivity(new Intent(this, MainActivity.class));
                            }
                            finish();
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed to fetch user role", Toast.LENGTH_SHORT).show()
                    );
        }


        btnLogin.setOnClickListener(v -> {
            loadingDialog.startLoading();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if(email.isEmpty() || password.isEmpty()){
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                loadingDialog.stopLoading();
                return;
            }

            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener(authResult -> {
                        String uid = Objects.requireNonNull(authResult.getUser()).getUid();
                        db.collection("users").document(uid).get()
                                .addOnSuccessListener(document -> {
                                    loadingDialog.stopLoading();
                                    if (document.exists()) {
                                        String role = document.getString("role");
                                        if ("admin".equals(role)) {
                                            startActivity(new Intent(this, AdminDashboardActivity.class));
                                        } else {
                                            startActivity(new Intent(this, MainActivity.class));
                                        }
                                        finish();
                                    }
                                });
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Login Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );


        });

        // Register button → open RegisterActivity
        btnRegister.setOnClickListener(view -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }
}
