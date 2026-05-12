package com.example.careercraft.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.careercraft.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Objects;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnSignIn;
    TextView tvSignUp;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // ✅ Check if user is already logged in
        if (mAuth.getCurrentUser() != null) {
            // User is already logged in, go directly to MainActivity
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnSignIn = findViewById(R.id.btn_sign_in);
        tvSignUp = findViewById(R.id.tv_sign_up);

        btnSignIn.setOnClickListener(v -> loginUser());

        tvSignUp.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, SignupActivity.class)));
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        // Get UID
                        String uid = Objects.requireNonNull(mAuth.getCurrentUser()).getUid();

                        // Fetch ALL user data from Firestore
                        db.collection("users").document(uid)
                                .get()
                                .addOnSuccessListener(doc -> {
                                    if (doc.exists()) {
                                        // Get all fields from Firestore
                                        String fullName = doc.getString("fullName");
                                        String email1 = doc.getString("email");
                                        String phone = doc.getString("phone");
                                        String location = doc.getString("location");
                                        String profilePictureUrl = doc.getString("profilePictureUrl");

                                        // Save all user data to SharedPreferences
                                        SharedPreferences sharedPref = getSharedPreferences("UserData", MODE_PRIVATE);
                                        SharedPreferences.Editor editor = sharedPref.edit();
                                        editor.putString("fullName", fullName != null ? fullName : "User");
                                        editor.putString("email", email1 != null ? email1 : email);
                                        editor.putString("phone", phone != null ? phone : "Not set");
                                        editor.putString("location", location != null ? location : "Location not set");
                                        editor.putString("profilePictureUrl", profilePictureUrl);
                                        editor.putBoolean("isLoggedIn", true); // ✅ Mark as logged in
                                        editor.apply();

                                        Toast.makeText(LoginActivity.this, "Welcome back!", Toast.LENGTH_SHORT).show();

                                        // Go to MainActivity
                                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                        startActivity(intent);
                                        finish();
                                    } else {
                                        // Document doesn't exist, create it
                                        Toast.makeText(LoginActivity.this, "Setting up your profile...", Toast.LENGTH_SHORT).show();
                                        createUserDocument(uid, email);
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(LoginActivity.this, "Failed to load user data!", Toast.LENGTH_SHORT).show();
                                    // Still allow login even if Firestore fails
                                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                                    finish();
                                });

                    } else {
                        Toast.makeText(LoginActivity.this,
                                "Login failed: " + Objects.requireNonNull(task.getException()).getMessage(),
                                Toast.LENGTH_LONG).show();
                    }

                });
    }

    // Helper method to create missing user document
    private void createUserDocument(String uid, String email) {
        java.util.Map<String, Object> userData = new java.util.HashMap<>();
        userData.put("fullName", "User");
        userData.put("email", email);
        userData.put("phone", null);
        userData.put("location", null);
        userData.put("profilePictureUrl", null);
        userData.put("createdAt", System.currentTimeMillis());

        db.collection("users").document(uid)
                .set(userData)
                .addOnSuccessListener(aVoid -> {
                    // Save to SharedPreferences
                    SharedPreferences sharedPref = getSharedPreferences("UserData", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPref.edit();
                    editor.putString("fullName", "User");
                    editor.putString("email", email);
                    editor.putString("phone", "Not set");
                    editor.putString("location", "Location not set");
                    editor.putString("profilePictureUrl", null);
                    editor.putBoolean("isLoggedIn", true);
                    editor.apply();

                    // Navigate to MainActivity
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(LoginActivity.this, "Failed to create profile", Toast.LENGTH_SHORT).show();
                    // Still allow access
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                });
    }
}