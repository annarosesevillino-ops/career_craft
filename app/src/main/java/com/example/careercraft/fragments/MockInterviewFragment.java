package com.example.careercraft.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.careercraft.R;

public class MockInterviewFragment extends Fragment {

    private Button btnGeneralInterview, btnTechnicalInterview, btnBehavioralInterview, btnExecutiveInterview;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mock_interview, container, false);

        // Initialize buttons
        btnGeneralInterview = view.findViewById(R.id.btn_general_interview);
        btnTechnicalInterview = view.findViewById(R.id.btn_technical_interview);
        btnBehavioralInterview = view.findViewById(R.id.btn_behavioral_interview);
        btnExecutiveInterview = view.findViewById(R.id.btn_executive_interview);

        // Set up button click listeners
        setupInterviewButtons();

        return view;
    }

    private void setupInterviewButtons() {
        // General Interview
        btnGeneralInterview.setOnClickListener(v -> {
            startAIInterview("General", "Beginner", 8);
        });

        // Technical Interview
        btnTechnicalInterview.setOnClickListener(v -> {
            startAIInterview("Technical", "Intermediate", 12);
        });

        // Behavioral Interview
        btnBehavioralInterview.setOnClickListener(v -> {
            startAIInterview("Behavioral", "Intermediate", 10);
        });

        // Executive Interview
        btnExecutiveInterview.setOnClickListener(v -> {
            startAIInterview("Executive", "Advanced", 15);
        });
    }

    private void startAIInterview(String interviewType, String difficulty, int questionCount) {
        // ✅ Increment interview count when user starts an interview
        HomeFragment.incrementInterviewCount(requireContext());

        // Navigate to AI Interview Activity/Fragment
        Bundle bundle = new Bundle();
        bundle.putString("interview_type", interviewType);
        bundle.putString("difficulty", difficulty);
        bundle.putInt("question_count", questionCount);

        AIInterviewFragment aiInterviewFragment = new AIInterviewFragment();
        aiInterviewFragment.setArguments(bundle);

        if (getActivity() != null) {
            getActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, aiInterviewFragment)
                    .addToBackStack(null)
                    .commit();
        }
    }
}