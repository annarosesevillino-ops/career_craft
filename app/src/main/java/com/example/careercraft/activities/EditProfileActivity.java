package com.example.careercraft.activities;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.careercraft.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private static final String TAG = "EditProfileActivity";

    private ImageView ivProfilePicture;
    private EditText etFullName, etPhone, etLocation;
    private Button btnSaveProfile, btnChangePhoto;
    private ProgressBar progressBar;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private Bitmap selectedImageBitmap;
    private String currentProfilePicturePath;
    private boolean imageChanged = false;

    // Activity result launchers
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<String> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize views
        ivProfilePicture = findViewById(R.id.iv_edit_profile_picture);
        etFullName = findViewById(R.id.et_edit_fullname);
        etPhone = findViewById(R.id.et_edit_phone);
        etLocation = findViewById(R.id.et_edit_location);
        btnSaveProfile = findViewById(R.id.btn_save_profile);
        btnChangePhoto = findViewById(R.id.btn_change_photo);
        progressBar = findViewById(R.id.progress_bar);

        // Setup activity result launchers
        setupActivityResultLaunchers();

        // Load current user data
        loadCurrentUserData();

        // Button listeners
        btnChangePhoto.setOnClickListener(v -> showImagePickerDialog());
        btnSaveProfile.setOnClickListener(v -> saveProfile());

        // Back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Edit Profile");
        }
    }

    private void setupActivityResultLaunchers() {
        // Gallery launcher
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            try {
                                InputStream imageStream = getContentResolver().openInputStream(selectedImageUri);
                                selectedImageBitmap = BitmapFactory.decodeStream(imageStream);
                                ivProfilePicture.setImageBitmap(selectedImageBitmap);
                                imageChanged = true;
                                Log.d(TAG, "Image selected from gallery");
                            } catch (IOException e) {
                                Log.e(TAG, "Error loading image", e);
                                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                }
        );

        // Camera launcher
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Bundle extras = result.getData().getExtras();
                        if (extras != null) {
                            selectedImageBitmap = (Bitmap) extras.get("data");
                            if (selectedImageBitmap != null) {
                                ivProfilePicture.setImageBitmap(selectedImageBitmap);
                                imageChanged = true;
                                Log.d(TAG, "Image captured from camera");
                            }
                        }
                    }
                }
        );

        // Permission launcher
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        showImagePickerDialog();
                    } else {
                        Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void loadCurrentUserData() {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String uid = mAuth.getCurrentUser().getUid();
        progressBar.setVisibility(View.VISIBLE);

        db.collection("users").document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    progressBar.setVisibility(View.GONE);

                    if (documentSnapshot.exists()) {
                        String fullName = documentSnapshot.getString("fullName");
                        String phone = documentSnapshot.getString("phone");
                        String location = documentSnapshot.getString("location");
                        currentProfilePicturePath = documentSnapshot.getString("profilePicturePath");

                        etFullName.setText(fullName != null ? fullName : "");
                        etPhone.setText(phone != null && !phone.equals("Not set") ? phone : "");
                        etLocation.setText(location != null && !location.equals("Location not set") ? location : "");

                        // Load profile picture from local storage
                        loadProfilePicture(currentProfilePicturePath);
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e(TAG, "Failed to load profile", e);
                    Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadProfilePicture(String imagePath) {
        if (imagePath != null && !imagePath.isEmpty()) {
            File imageFile = new File(imagePath);
            if (imageFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
                if (bitmap != null) {
                    ivProfilePicture.setImageBitmap(bitmap);
                } else {
                    ivProfilePicture.setImageResource(R.drawable.ic_default_profile);
                }
            } else {
                ivProfilePicture.setImageResource(R.drawable.ic_default_profile);
            }
        } else {
            ivProfilePicture.setImageResource(R.drawable.ic_default_profile);
        }
    }

    private void showImagePickerDialog() {
        String[] options = {"Choose from Gallery", "Take Photo", "Remove Photo", "Cancel"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Change Profile Picture");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                openGallery();
            } else if (which == 1) {
                openCamera();
            } else if (which == 2) {
                removePhoto();
            } else {
                dialog.dismiss();
            }
        });
        builder.show();
    }

    private void openGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);
                return;
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
                return;
            }
        }

        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private void openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.CAMERA);
            return;
        }

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            cameraLauncher.launch(intent);
        } else {
            Toast.makeText(this, "No camera app found", Toast.LENGTH_SHORT).show();
        }
    }

    private void removePhoto() {
        selectedImageBitmap = null;
        imageChanged = true;
        ivProfilePicture.setImageResource(R.drawable.ic_default_profile);
        Toast.makeText(this, "Photo will be removed when you save", Toast.LENGTH_SHORT).show();
    }

    private void saveProfile() {
        String fullName = etFullName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String location = etLocation.getText().toString().trim();

        if (fullName.isEmpty()) {
            etFullName.setError("Name is required");
            etFullName.requestFocus();
            return;
        }

        btnSaveProfile.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);

        String uid = mAuth.getCurrentUser().getUid();

        // Save image locally if changed
        String imagePath = currentProfilePicturePath;
        if (imageChanged) {
            if (selectedImageBitmap != null) {
                imagePath = saveImageToInternalStorage(selectedImageBitmap, uid);
            } else {
                // User removed the photo
                deleteOldProfilePicture(currentProfilePicturePath);
                imagePath = null;
            }
        }

        saveProfileToFirestore(uid, fullName, phone, location, imagePath);
    }

    private String saveImageToInternalStorage(Bitmap bitmap, String uid) {
        try {
            // Delete old profile picture first
            deleteOldProfilePicture(currentProfilePicturePath);

            // Create directory for profile pictures
            File directory = new File(getFilesDir(), "profile_pictures");
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // Create file with unique name
            String filename = uid + "_profile.jpg";
            File file = new File(directory, filename);

            // Compress and save bitmap
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos);
            fos.close();

            Log.d(TAG, "Image saved to: " + file.getAbsolutePath());
            return file.getAbsolutePath();

        } catch (IOException e) {
            Log.e(TAG, "Error saving image", e);
            Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void deleteOldProfilePicture(String imagePath) {
        if (imagePath != null && !imagePath.isEmpty()) {
            File oldFile = new File(imagePath);
            if (oldFile.exists()) {
                boolean deleted = oldFile.delete();
                Log.d(TAG, "Old profile picture deleted: " + deleted);
            }
        }
    }

    private void saveProfileToFirestore(String uid, String fullName, String phone, String location, String profilePicturePath) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", fullName);
        updates.put("phone", phone.isEmpty() ? null : phone);
        updates.put("location", location.isEmpty() ? null : location);
        updates.put("profilePicturePath", profilePicturePath);

        Log.d(TAG, "Saving to Firestore...");

        db.collection("users").document(uid)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Profile saved successfully");

                    // Save to SharedPreferences
                    SharedPreferences sharedPref = getSharedPreferences("UserData", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPref.edit();
                    editor.putString("fullName", fullName);
                    editor.putString("phone", phone.isEmpty() ? "Not set" : phone);
                    editor.putString("location", location.isEmpty() ? "Location not set" : location);
                    editor.putString("profilePicturePath", profilePicturePath != null ? profilePicturePath : "");
                    editor.apply();

                    progressBar.setVisibility(View.GONE);
                    btnSaveProfile.setEnabled(true);

                    Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save profile", e);
                    progressBar.setVisibility(View.GONE);
                    btnSaveProfile.setEnabled(true);
                    Toast.makeText(this, "Failed to save: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}