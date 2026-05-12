package com.example.careercraft.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import com.example.careercraft.R;
import com.example.careercraft.activities.EditProfileActivity;
import com.example.careercraft.activities.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;

public class ProfileFragment extends Fragment {

    private ImageView ivProfilePicture;
    private TextView tvProfileName, tvProfileEmail, tvProfilePhone, tvProfileLocation;
    private Button btnEditProfile, btnLogout;
    private SwitchCompat switchJobAlerts, switchInterviewReminders, switchSkillUpdates, switchWeeklyReports;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private SharedPreferences notificationPrefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize SharedPreferences for notifications
        notificationPrefs = requireActivity().getSharedPreferences("NotificationPrefs", Context.MODE_PRIVATE);

        // Initialize views
        ivProfilePicture = view.findViewById(R.id.iv_profile_picture);
        tvProfileName = view.findViewById(R.id.tv_profile_name);
        tvProfileEmail = view.findViewById(R.id.tv_profile_email);
        tvProfilePhone = view.findViewById(R.id.tv_profile_phone);
        tvProfileLocation = view.findViewById(R.id.tv_profile_location);
        btnEditProfile = view.findViewById(R.id.btn_edit_profile);
        btnLogout = view.findViewById(R.id.btn_logout);

        // Notification switches
        switchJobAlerts = view.findViewById(R.id.switch_job_alerts);
        switchInterviewReminders = view.findViewById(R.id.switch_interview_reminders);
        switchSkillUpdates = view.findViewById(R.id.switch_skill_updates);
        switchWeeklyReports = view.findViewById(R.id.switch_weekly_reports);

        // Load user data automatically from Firebase
        loadUserDataFromFirebase();

        // Load notification preferences
        loadNotificationPreferences();

        // Set up button listeners
        btnEditProfile.setOnClickListener(v -> editProfile());
        btnLogout.setOnClickListener(v -> logout());

        // Set up switch listeners
        setupNotificationSwitches();

        return view;
    }

    private void loadUserDataFromFirebase() {
        // First load from SharedPreferences (cached data - instant display)
        SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
        String cachedName = sharedPref.getString("fullName", "User");
        String cachedEmail = sharedPref.getString("email", "user@email.com");
        String cachedPhone = sharedPref.getString("phone", "Not set");
        String cachedLocation = sharedPref.getString("location", "Location not set");
        String cachedProfilePicturePath = sharedPref.getString("profilePicturePath", "");

        // Display cached data immediately
        tvProfileName.setText(cachedName);
        tvProfileEmail.setText(cachedEmail);
        tvProfilePhone.setText(cachedPhone);
        tvProfileLocation.setText(cachedLocation);

        // Load cached profile picture
        loadProfilePicture(cachedProfilePicturePath);

        // Then fetch fresh data from Firebase (authoritative source)
        if (mAuth.getCurrentUser() != null) {
            String uid = mAuth.getCurrentUser().getUid();
            String firebaseEmail = mAuth.getCurrentUser().getEmail();

            // Update email from Firebase Auth (always accurate)
            if (firebaseEmail != null && !firebaseEmail.isEmpty()) {
                tvProfileEmail.setText(firebaseEmail);
                sharedPref.edit().putString("email", firebaseEmail).apply();
            }

            // Fetch full profile from Firestore
            db.collection("users").document(uid)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String fullName = documentSnapshot.getString("fullName");
                            String email = documentSnapshot.getString("email");
                            String phone = documentSnapshot.getString("phone");
                            String location = documentSnapshot.getString("location");
                            String profilePicturePath = documentSnapshot.getString("profilePicturePath");

                            // Update UI with fresh data
                            if (fullName != null && !fullName.isEmpty()) {
                                tvProfileName.setText(fullName);
                            }

                            if (phone != null && !phone.isEmpty()) {
                                tvProfilePhone.setText(phone);
                            } else {
                                tvProfilePhone.setText("Not set");
                            }

                            if (location != null && !location.isEmpty()) {
                                tvProfileLocation.setText(location);
                            } else {
                                tvProfileLocation.setText("Location not set");
                            }

                            // Update profile picture
                            loadProfilePicture(profilePicturePath);

                            // Update cache
                            SharedPreferences.Editor editor = sharedPref.edit();
                            if (fullName != null) editor.putString("fullName", fullName);
                            if (email != null) editor.putString("email", email);
                            editor.putString("phone", phone != null ? phone : "Not set");
                            editor.putString("location", location != null ? location : "Location not set");
                            editor.putString("profilePicturePath", profilePicturePath != null ? profilePicturePath : "");
                            editor.apply();
                        }
                    })
                    .addOnFailureListener(e -> {
                        // Failed to load from Firebase - keep using cached data
                        Toast.makeText(getContext(), "Using cached profile data", Toast.LENGTH_SHORT).show();
                    });
        }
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

    private void loadNotificationPreferences() {
        // Load saved notification preferences
        switchJobAlerts.setChecked(notificationPrefs.getBoolean("job_alerts", true));
        switchInterviewReminders.setChecked(notificationPrefs.getBoolean("interview_reminders", true));
        switchSkillUpdates.setChecked(notificationPrefs.getBoolean("skill_updates", false));
        switchWeeklyReports.setChecked(notificationPrefs.getBoolean("weekly_reports", true));
    }

    private void setupNotificationSwitches() {
        switchJobAlerts.setOnCheckedChangeListener((buttonView, isChecked) -> {
            notificationPrefs.edit().putBoolean("job_alerts", isChecked).apply();
            Toast.makeText(getContext(), "Job Alerts " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        switchInterviewReminders.setOnCheckedChangeListener((buttonView, isChecked) -> {
            notificationPrefs.edit().putBoolean("interview_reminders", isChecked).apply();
            Toast.makeText(getContext(), "Interview Reminders " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        switchSkillUpdates.setOnCheckedChangeListener((buttonView, isChecked) -> {
            notificationPrefs.edit().putBoolean("skill_updates", isChecked).apply();
            Toast.makeText(getContext(), "Skill Updates " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        switchWeeklyReports.setOnCheckedChangeListener((buttonView, isChecked) -> {
            notificationPrefs.edit().putBoolean("weekly_reports", isChecked).apply();
            Toast.makeText(getContext(), "Weekly Reports " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });
    }

    private void editProfile() {
        // Navigate to Edit Profile Activity
        Intent intent = new Intent(getActivity(), EditProfileActivity.class);
        startActivity(intent);
    }

    private void logout() {
        // Show confirmation dialog
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    // Sign out from Firebase
                    mAuth.signOut();

                    // Clear SharedPreferences
                    SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
                    sharedPref.edit().clear().apply();

                    // Clear progress data
                    SharedPreferences progressPrefs = requireActivity().getSharedPreferences("UserProgress", Context.MODE_PRIVATE);
                    progressPrefs.edit().clear().apply();

                    // Clear notification preferences
                    notificationPrefs.edit().clear().apply();

                    // Navigate to Login Activity
                    Intent intent = new Intent(getActivity(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);

                    Toast.makeText(getContext(), "Logged out successfully!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh user data when returning to profile (this will load updated data from EditProfile)
        loadUserDataFromFirebase();
    }
}