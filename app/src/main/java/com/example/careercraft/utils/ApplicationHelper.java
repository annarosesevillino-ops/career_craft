package com.example.careercraft.utils;

import android.content.Context;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * Helper class to save and manage job applications
 */
public class ApplicationHelper {

    /**
     * Save a new job application to Firestore
     *
     * @param context Application context
     * @param jobTitle The job title (e.g., "Frontend Developer")
     * @param company The company name (e.g., "TechCorp")
     */
    public static void saveApplication(Context context, String jobTitle, String company) {
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = mAuth.getCurrentUser().getUid();
        long timestamp = System.currentTimeMillis();

        // Create application data
        Map<String, Object> applicationData = new HashMap<>();
        applicationData.put("userId", uid);
        applicationData.put("jobTitle", jobTitle);
        applicationData.put("company", company);
        applicationData.put("timestamp", timestamp);
        applicationData.put("status", "Applied"); // Can be: Applied, Interview, Rejected, Accepted

        // Save to Firestore
        db.collection("applications")
                .add(applicationData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(context, "Application saved!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to save application: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * Save application with additional details
     */
    public static void saveApplicationWithDetails(Context context, String jobTitle, String company,
                                                  String coverLetterContent) {
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = mAuth.getCurrentUser().getUid();
        long timestamp = System.currentTimeMillis();

        // Create application data
        Map<String, Object> applicationData = new HashMap<>();
        applicationData.put("userId", uid);
        applicationData.put("jobTitle", jobTitle);
        applicationData.put("company", company);
        applicationData.put("timestamp", timestamp);
        applicationData.put("status", "Applied");
        applicationData.put("coverLetter", coverLetterContent);

        // Save to Firestore
        db.collection("applications")
                .add(applicationData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(context, "✅ Application saved successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to save: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }
}

/*
HOW TO USE:

1. When user generates a cover letter, call:
   ApplicationHelper.saveApplication(getContext(), "Frontend Developer", "TechCorp");

2. With cover letter content:
   ApplicationHelper.saveApplicationWithDetails(
       getContext(),
       "Frontend Developer",
       "TechCorp",
       coverLetterContent
   );

3. The application will automatically appear in Recent Applications!
*/