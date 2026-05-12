package com.example.careercraft.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.careercraft.R;
import com.example.careercraft.fragments.HomeFragment;
import com.example.careercraft.fragments.MockInterviewFragment;
import com.example.careercraft.fragments.ProfileFragment;
import com.example.careercraft.fragments.ResumeBuilderFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ✅ FIX: Initialize bottomNav BEFORE using it
        bottomNav = findViewById(R.id.bottom_nav);

        // Load default fragment
        loadFragment(new HomeFragment());

        // Set up navigation listener
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment f = null;
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                f = new HomeFragment();
            } else if (id == R.id.nav_resume) {
                f = new ResumeBuilderFragment();
            } else if (id == R.id.nav_interview) {
                f = new MockInterviewFragment();
            } else if (id == R.id.nav_profile) {
                f = new ProfileFragment();
            }

            if (f != null) {
                loadFragment(f);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment f) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, f)
                .commit();
    }
}