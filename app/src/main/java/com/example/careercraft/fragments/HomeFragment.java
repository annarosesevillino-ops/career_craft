package com.example.careercraft.fragments;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.careercraft.R;

public class HomeFragment extends Fragment {

    private TextView tvWelcome;
    private TextView tvResumeCount, tvInterviewCount, tvJobCount;
    private ProgressBar progressBar;
    private Button btnCreateResume, btnCoverLetter, btnStartInterview;

    private SharedPreferences progressPrefs;

    @SuppressLint("SetTextI18n")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Initialize SharedPreferences for tracking progress
        progressPrefs = requireActivity().getSharedPreferences("UserProgress", Context.MODE_PRIVATE);

        // Initialize views
        tvWelcome = view.findViewById(R.id.tv_welcome);
        tvResumeCount = view.findViewById(R.id.tv_resume_count);
        tvInterviewCount = view.findViewById(R.id.tv_interview_count);
        tvJobCount = view.findViewById(R.id.tv_job_count);
        progressBar = view.findViewById(R.id.progress_bar);

        btnCreateResume = view.findViewById(R.id.btn_create_resume);
        btnCoverLetter = view.findViewById(R.id.btn_cover_letter);
        btnStartInterview = view.findViewById(R.id.btn_start_interview);

        // Load user name from SharedPreferences
        SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
        String fullName = sharedPref.getString("fullName", "User");

        // Display welcome message
        tvWelcome.setText("Welcome, " + fullName + "!");

        // Load and display progress stats
        loadProgressStats();

        // Set up button click listeners
        setupButtonListeners();

        return view;
    }

    private void loadProgressStats() {
        // Get counts from SharedPreferences
        int resumeCount = progressPrefs.getInt("resume_count", 0);
        int interviewCount = progressPrefs.getInt("interview_count", 0);
        int jobCount = progressPrefs.getInt("job_count", 0);

        // Display counts
        tvResumeCount.setText(String.valueOf(resumeCount));
        tvInterviewCount.setText(String.valueOf(interviewCount));
        tvJobCount.setText(String.valueOf(jobCount));

        // Calculate and update progress bar
        int totalProgress = calculateProgress(resumeCount, interviewCount, jobCount);
        progressBar.setProgress(totalProgress);
    }

    private int calculateProgress(int resumes, int interviews, int jobs) {
        // Weight each activity (total = 100%)
        // Resume: 35%, Interview: 35%, Jobs: 30%
        int resumeProgress = Math.min(resumes * 12, 35);  // Max 35% (3 resumes)
        int interviewProgress = Math.min(interviews * 7, 35);  // Max 35% (5 interviews)
        int jobProgress = Math.min(jobs * 10, 30);  // Max 30% (3 jobs)

        return resumeProgress + interviewProgress + jobProgress;
    }

    private void setupButtonListeners() {
        // Create Resume button - Navigate to Resume Builder Fragment
        btnCreateResume.setOnClickListener(v -> {
            navigateToFragment(new ResumeBuilderFragment());
        });

        // Cover Letter button - Navigate to Resume Builder
        btnCoverLetter.setOnClickListener(v -> {
            navigateToFragment(new CoverLetterFragment());
        });

        // Start Interview button - Navigate to Mock Interview Fragment
        btnStartInterview.setOnClickListener(v -> {
            navigateToFragment(new MockInterviewFragment());
        });
    }

    private void navigateToFragment(Fragment fragment) {
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh progress stats when returning to home
        loadProgressStats();
    }

    // Helper method for other fragments to update progress
    public static void incrementResumeCount(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("UserProgress", Context.MODE_PRIVATE);
        int currentCount = prefs.getInt("resume_count", 0);
        prefs.edit().putInt("resume_count", currentCount + 1).apply();
    }

    public static void incrementInterviewCount(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("UserProgress", Context.MODE_PRIVATE);
        int currentCount = prefs.getInt("interview_count", 0);
        prefs.edit().putInt("interview_count", currentCount + 1).apply();
    }

    public static void incrementJobCount(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("UserProgress", Context.MODE_PRIVATE);
        int currentCount = prefs.getInt("job_count", 0);
        prefs.edit().putInt("job_count", currentCount + 1).apply();
    }
}