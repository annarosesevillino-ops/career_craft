package com.example.careercraft.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.careercraft.R;
import com.example.careercraft.utils.GeminiApiHelper;

public class AIInterviewFragment extends Fragment {

    private static final String TAG = "AIInterviewFragment";

    private TextView tvInterviewTitle, tvQuestionNumber, tvAIQuestion, tvFeedback;
    private EditText etUserAnswer;
    private Button btnSubmitAnswer, btnNextQuestion, btnFinishInterview;
    private ProgressBar progressBar, loadingProgress;

    private String interviewType;
    private String difficulty;
    private int totalQuestions;
    private int currentQuestionIndex = 0;
    private StringBuilder conversationHistory = new StringBuilder();
    private String currentQuestion = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ai_interview, container, false);

        // Get interview parameters from arguments
        if (getArguments() != null) {
            interviewType = getArguments().getString("interview_type", "General");
            difficulty = getArguments().getString("difficulty", "Beginner");
            totalQuestions = getArguments().getInt("question_count", 8);
        }

        initializeViews(view);
        setupClickListeners();

        // Start the interview by loading first question
        loadNextQuestion();

        return view;
    }

    private void initializeViews(View view) {
        tvInterviewTitle = view.findViewById(R.id.tv_interview_title);
        tvQuestionNumber = view.findViewById(R.id.tv_question_number);
        tvAIQuestion = view.findViewById(R.id.tv_ai_question);
        tvFeedback = view.findViewById(R.id.tv_feedback);
        etUserAnswer = view.findViewById(R.id.et_user_answer);
        btnSubmitAnswer = view.findViewById(R.id.btn_submit_answer);
        btnNextQuestion = view.findViewById(R.id.btn_next_question);
        btnFinishInterview = view.findViewById(R.id.btn_finish_interview);
        progressBar = view.findViewById(R.id.progress_bar);
        loadingProgress = view.findViewById(R.id.loading_progress);

        tvInterviewTitle.setText(interviewType + " Interview - " + difficulty);
        progressBar.setMax(totalQuestions);
        updateQuestionNumber();
    }

    private void setupClickListeners() {
        btnSubmitAnswer.setOnClickListener(v -> submitAnswer());
        btnNextQuestion.setOnClickListener(v -> loadNextQuestion());
        btnFinishInterview.setOnClickListener(v -> finishInterview());
    }

    private void updateQuestionNumber() {
        tvQuestionNumber.setText("Question " + currentQuestionIndex + " of " + totalQuestions);
        progressBar.setProgress(currentQuestionIndex);
    }

    /**
     * Load the next interview question from AI
     */
    private void loadNextQuestion() {
        if (currentQuestionIndex >= totalQuestions) {
            showInterviewComplete();
            return;
        }

        // Reset UI for new question
        etUserAnswer.setText("");
        etUserAnswer.setEnabled(true);
        tvFeedback.setVisibility(View.GONE);
        btnSubmitAnswer.setVisibility(View.VISIBLE);
        btnSubmitAnswer.setEnabled(true);
        btnNextQuestion.setVisibility(View.GONE);
        btnFinishInterview.setVisibility(View.GONE);

        currentQuestionIndex++;
        updateQuestionNumber();

        // Build prompt for AI to generate interview question
        String prompt = buildQuestionPrompt();
        Log.d(TAG, "Requesting question " + currentQuestionIndex + " from AI");

        // Call Gemini API to get interview question
        callGeminiAPI(prompt, new ApiCallback() {
            @Override
            public void onSuccess(String response) {
                currentQuestion = response;
                displayQuestion(response);
                Log.d(TAG, "Question received: " + response);
            }

            @Override
            public void onError(String error) {
                showError("Failed to load question: " + error);
                Log.e(TAG, "Error loading question: " + error);
            }
        });
    }

    /**
     * Submit user's answer and get AI feedback
     */
    private void submitAnswer() {
        String userAnswer = etUserAnswer.getText().toString().trim();

        if (userAnswer.isEmpty()) {
            Toast.makeText(getContext(), "Please provide an answer", Toast.LENGTH_SHORT).show();
            return;
        }

        // Disable input while processing
        etUserAnswer.setEnabled(false);
        btnSubmitAnswer.setEnabled(false);
        btnSubmitAnswer.setVisibility(View.GONE);

        // Add to conversation history
        conversationHistory.append("\n\n--- Question ").append(currentQuestionIndex).append(" ---\n");
        conversationHistory.append("Interviewer: ").append(currentQuestion).append("\n");
        conversationHistory.append("Candidate: ").append(userAnswer);

        Log.d(TAG, "Submitting answer for feedback");

        // Build prompt for AI to provide feedback
        String feedbackPrompt = buildFeedbackPrompt(userAnswer);

        // Call Gemini API to get feedback
        callGeminiAPI(feedbackPrompt, new ApiCallback() {
            @Override
            public void onSuccess(String response) {
                displayFeedback(response);
                Log.d(TAG, "Feedback received: " + response);
            }

            @Override
            public void onError(String error) {
                showError("Failed to get feedback: " + error);
                btnSubmitAnswer.setVisibility(View.VISIBLE);
                btnSubmitAnswer.setEnabled(true);
                etUserAnswer.setEnabled(true);
                Log.e(TAG, "Error getting feedback: " + error);
            }
        });
    }

    /**
     * Build prompt for AI to generate interview question
     */
    private String buildQuestionPrompt() {
        StringBuilder prompt = new StringBuilder();

        prompt.append("You are an experienced professional interviewer conducting a ");
        prompt.append(interviewType).append(" interview at ").append(difficulty).append(" level.\n\n");

        prompt.append("This is question ").append(currentQuestionIndex).append(" of ");
        prompt.append(totalQuestions).append(".\n\n");

        // Interview type specific instructions
        switch (interviewType) {
            case "General":
                prompt.append("Ask a professional general interview question that covers:\n");
                prompt.append("- Career goals and motivation\n");
                prompt.append("- Strengths and areas for growth\n");
                prompt.append("- Work experience and achievements\n");
                prompt.append("- Cultural fit and values\n\n");
                break;

            case "Technical":
                prompt.append("Ask a technical interview question appropriate for ").append(difficulty).append(" level:\n");
                if (difficulty.equals("Beginner")) {
                    prompt.append("- Basic programming concepts (variables, loops, functions)\n");
                    prompt.append("- Simple data structures (arrays, strings)\n");
                    prompt.append("- Basic problem-solving\n\n");
                } else if (difficulty.equals("Intermediate")) {
                    prompt.append("- Algorithms and data structures\n");
                    prompt.append("- Object-oriented programming\n");
                    prompt.append("- Database concepts\n");
                    prompt.append("- Problem-solving with code\n\n");
                } else {
                    prompt.append("- Advanced algorithms and optimization\n");
                    prompt.append("- System design and architecture\n");
                    prompt.append("- Scalability and performance\n");
                    prompt.append("- Design patterns\n\n");
                }
                break;

            case "Behavioral":
                prompt.append("Ask a behavioral interview question using the STAR method:\n");
                prompt.append("- Situation: Context and background\n");
                prompt.append("- Task: What needed to be done\n");
                prompt.append("- Action: What they did\n");
                prompt.append("- Result: The outcome\n\n");
                prompt.append("Focus on: teamwork, conflict resolution, leadership, problem-solving, or adaptability.\n\n");
                break;

            case "Executive":
                prompt.append("Ask an executive-level strategic question covering:\n");
                prompt.append("- Leadership philosophy and style\n");
                prompt.append("- Strategic decision-making\n");
                prompt.append("- Change management\n");
                prompt.append("- Vision and company growth\n");
                prompt.append("- Building and managing teams\n\n");
                break;
        }

        // Add conversation context if this isn't the first question
        if (conversationHistory.length() > 0) {
            prompt.append("Previous conversation:\n");
            prompt.append(conversationHistory.toString());
            prompt.append("\n\nBased on the conversation so far, ask a relevant follow-up or progressive question.\n\n");
        }

        prompt.append("IMPORTANT: Provide ONLY the interview question. Do not include any preamble, ");
        prompt.append("explanations, or additional text. Just the question itself.");

        return prompt.toString();
    }

    /**
     * Build prompt for AI to provide feedback on answer
     */
    private String buildFeedbackPrompt(String answer) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("You are an interview coach providing feedback on a candidate's answer.\n\n");

        prompt.append("Interview Type: ").append(interviewType).append("\n");
        prompt.append("Level: ").append(difficulty).append("\n\n");

        prompt.append("Question: ").append(currentQuestion).append("\n\n");

        prompt.append("Candidate's Answer:\n").append(answer).append("\n\n");

        prompt.append("Provide constructive feedback (2-3 sentences) that:\n");
        prompt.append("1. Acknowledges what they did well\n");
        prompt.append("2. Suggests one specific improvement\n");
        prompt.append("3. Encourages them professionally\n\n");

        prompt.append("Be supportive, specific, and actionable. Do not be overly critical.");

        return prompt.toString();
    }

    /**
     * Call Gemini API with the prompt using GeminiApiHelper
     */
    private void callGeminiAPI(String prompt, ApiCallback callback) {
        if (getActivity() == null) return;

        // Use the centralized GeminiApiHelper
        GeminiApiHelper.callGeminiAPI(getContext(), prompt, new GeminiApiHelper.ApiCallback() {
            @Override
            public void onLoading() {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        loadingProgress.setVisibility(View.VISIBLE);
                    });
                }
            }

            @Override
            public void onSuccess(String response) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        loadingProgress.setVisibility(View.GONE);
                        callback.onSuccess(response);
                    });
                }
            }

            @Override
            public void onError(String error) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        loadingProgress.setVisibility(View.GONE);
                        callback.onError(error);
                    });
                }
            }
        });
    }

    /**
     * Display the AI-generated question
     */
    private void displayQuestion(String question) {
        tvAIQuestion.setText(question);
    }

    /**
     * Display the AI-generated feedback
     */
    private void displayFeedback(String feedback) {
        tvFeedback.setText("💡 Feedback: " + feedback);
        tvFeedback.setVisibility(View.VISIBLE);

        // Show appropriate navigation button
        if (currentQuestionIndex < totalQuestions) {
            btnNextQuestion.setVisibility(View.VISIBLE);
        } else {
            btnFinishInterview.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Show error message
     */
    private void showError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();

        if (currentQuestionIndex == 1) {
            tvAIQuestion.setText("⚠ Unable to connect to AI service.\n\n" +
                    "Please check:\n" +
                    "• Internet connection\n" +
                    "• API key in ApiConfig.java\n\n" +
                    "Error: " + message);
        } else {
            tvAIQuestion.setText("⚠ Error: " + message);
        }

        btnSubmitAnswer.setVisibility(View.GONE);
        btnNextQuestion.setVisibility(View.VISIBLE);
        btnNextQuestion.setText("🔄 Retry");
    }

    /**
     * Show interview completion screen
     */
    private void showInterviewComplete() {
        tvAIQuestion.setText("🎉 Interview Complete!\n\n" +
                "Congratulations on completing the " + interviewType + " interview!\n\n" +
                "✅ Questions Answered: " + totalQuestions + "\n" +
                "📊 Difficulty Level: " + difficulty + "\n\n" +
                "Keep practicing to improve your interview skills!");

        etUserAnswer.setVisibility(View.GONE);
        btnSubmitAnswer.setVisibility(View.GONE);
        btnNextQuestion.setVisibility(View.GONE);
        btnFinishInterview.setVisibility(View.VISIBLE);
        btnFinishInterview.setText("🏠 Return to Home");
        tvFeedback.setVisibility(View.GONE);
    }

    /**
     * Finish interview and return to home
     */
    private void finishInterview() {
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
        }
    }

    /**
     * Callback interface for API responses
     */
    private interface ApiCallback {
        void onSuccess(String response);
        void onError(String error);
    }
}