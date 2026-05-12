//package com.example.careercraft.fragments;
//
//import static com.example.careercraft.utils.GeminiApiHelper.callGeminiAPI;
//
//import android.app.Dialog;
//import android.content.ClipData;
//import android.content.ClipboardManager;
//import android.content.Context;
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.os.Bundle;
//import android.text.Editable;
//import android.text.TextWatcher;
//import android.util.Log;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.LinearLayout;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import android.graphics.pdf.PdfDocument;
//import android.net.Uri;
//import android.os.Build;
//import android.os.Environment;
//import android.provider.MediaStore;
//import androidx.core.content.FileProvider;
//import java.io.File;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import android.content.ContentValues;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import androidx.fragment.app.Fragment;
//
//import com.example.careercraft.BuildConfig;
//import com.example.careercraft.R;
//import com.example.careercraft.utils.ApiConfig;
//import com.example.careercraft.utils.GeminiApiHelper;
//import com.google.android.material.button.MaterialButton;
//import com.google.android.material.textfield.TextInputEditText;
//import com.google.firebase.auth.FirebaseAuth;
//import com.google.firebase.firestore.FirebaseFirestore;
//import com.google.firebase.firestore.Query;
//import com.google.firebase.firestore.QueryDocumentSnapshot;
//
//import org.json.JSONArray;
//import org.json.JSONObject;
//
//import java.io.BufferedReader;
//import java.io.InputStreamReader;
//import java.io.OutputStream;
//import java.net.HttpURLConnection;
//import java.net.URL;
//import java.text.SimpleDateFormat;
//import java.util.Date;
//import java.util.HashMap;
//import java.util.Locale;
//import java.util.Map;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//
//public class CoverLetterFragment extends Fragment {
//
//    private static final String TAG = "CoverLetterFragment";
//
//    private TextView tvUserName, tvUserSkills;
//    private Button btnGenerateCoverLetter, btnViewAllApplications;
//    private LinearLayout applicationsContainer;
//
//    private FirebaseAuth mAuth;
//    private FirebaseFirestore db;
//    private ExecutorService executorService;
//
//    @Nullable
//    @Override
//    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
//                             @Nullable Bundle savedInstanceState) {
//        View view = inflater.inflate(R.layout.fragment_cover_letter, container, false);
//
//        // Initialize Firebase
//        mAuth = FirebaseAuth.getInstance();
//        db = FirebaseFirestore.getInstance();
//        executorService = Executors.newSingleThreadExecutor();
//
//        // Initialize views
//        tvUserName = view.findViewById(R.id.tv_user_name);
//        tvUserSkills = view.findViewById(R.id.tv_user_skills);
//        btnGenerateCoverLetter = view.findViewById(R.id.btn_generate_cover_letter);
//        btnViewAllApplications = view.findViewById(R.id.btn_view_all_applications);
//        applicationsContainer = view.findViewById(R.id.applications_container);
//
//        // Validate API key
////        if (!ApiConfig.isApiKeyValid()) {
////            Toast.makeText(getContext(), "⚠️ Invalid API Key! Please check ApiConfig.", Toast.LENGTH_LONG).show();
////        }
//
//        // Load user data from Firebase
//        loadUserDataFromFirebase();
//
//        // Load recent applications
//        loadRecentApplications();
//
//        // Set up button listeners
//        btnGenerateCoverLetter.setOnClickListener(v -> showCoverLetterDialog());
//        btnViewAllApplications.setOnClickListener(v -> viewAllApplications());
//
//        return view;
//    }
//
//    private void loadUserDataFromFirebase() {
//        SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
//        String cachedName = sharedPref.getString("fullName", null);
//
//        if (cachedName != null && !cachedName.isEmpty()) {
//            tvUserName.setText(cachedName);
//            loadUserSkills();
//        }
//
//        if (mAuth.getCurrentUser() != null) {
//            String uid = mAuth.getCurrentUser().getUid();
//
//            db.collection("users").document(uid)
//                    .get()
//                    .addOnSuccessListener(documentSnapshot -> {
//                        if (documentSnapshot.exists()) {
//                            String fullName = documentSnapshot.getString("fullName");
//                            String email = documentSnapshot.getString("email");
//
//                            if (fullName != null) {
//                                tvUserName.setText(fullName);
//
//                                SharedPreferences.Editor editor = sharedPref.edit();
//                                editor.putString("fullName", fullName);
//                                if (email != null) {
//                                    editor.putString("email", email);
//                                }
//                                editor.apply();
//                            }
//
//                            loadUserSkills();
//                        } else {
//                            if (cachedName == null) {
//                                tvUserName.setText("User");
//                            }
//                        }
//                    })
//                    .addOnFailureListener(e -> {
//                        if (cachedName == null) {
//                            tvUserName.setText("User");
//                        }
//                    });
//        } else {
//            tvUserName.setText(cachedName != null ? cachedName : "User");
//        }
//    }
//
//    private void loadUserSkills() {
//        SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
//        String skills = sharedPref.getString("skills", "React, TypeScript, Node.js, Team Lead");
//        tvUserSkills.setText(skills);
//    }
//
//    private void showCoverLetterDialog() {
//        Dialog dialog = new Dialog(requireContext());
//        dialog.setContentView(R.layout.dialog_cover_letter_generator);
//        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
//        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
//
//        // Initialize dialog views
//        TextInputEditText etJobTitle = dialog.findViewById(R.id.et_job_title);
//        TextInputEditText etCompany = dialog.findViewById(R.id.et_company);
//        TextInputEditText etJobDescription = dialog.findViewById(R.id.et_job_description);
//        TextInputEditText etYourExperience = dialog.findViewById(R.id.et_your_experience);
//        MaterialButton btnGenerate = dialog.findViewById(R.id.btn_generate);
//        MaterialButton btnCancel = dialog.findViewById(R.id.btn_cancel);
//
//        btnCancel.setOnClickListener(v -> dialog.dismiss());
//
//        btnGenerate.setOnClickListener(v -> {
//            String jobTitle = etJobTitle.getText().toString().trim();
//            String company = etCompany.getText().toString().trim();
//            String jobDescription = etJobDescription.getText().toString().trim();
//            String experience = etYourExperience.getText().toString().trim();
//
//            if (jobTitle.isEmpty() || company.isEmpty()) {
//                Toast.makeText(getContext(), "Please fill in Job Title and Company", Toast.LENGTH_SHORT).show();
//                return;
//            }
//
//            dialog.dismiss();
//            generateCoverLetterWithAI(jobTitle, company, jobDescription, experience);
//        });
//
//        dialog.show();
//    }
//
//    private void generateCoverLetterWithAI(String jobTitle, String company, String jobDescription, String experience) {
//        Dialog progressDialog = new Dialog(requireContext());
//        progressDialog.setContentView(R.layout.dialog_generating_progress);
//        progressDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
//        progressDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
//        progressDialog.setCancelable(false);
//        progressDialog.show();
//
//        SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
//        String fullName = sharedPref.getString("fullName", "Applicant");
//        String skills = sharedPref.getString("skills", "");
//
//        executorService.execute(() -> {
//            try {
//                String coverLetter = callGeminiAPI(jobTitle, company, jobDescription, experience, fullName, skills);
//
//                requireActivity().runOnUiThread(() -> {
//                    progressDialog.dismiss();
//                    showCoverLetterResult(coverLetter, jobTitle, company);
//                    saveApplicationToFirestore(jobTitle, company, coverLetter);
//                });
//            } catch (Exception e) {
//                Log.e(TAG, "Error generating cover letter", e);
//                requireActivity().runOnUiThread(() -> {
//                    progressDialog.dismiss();
//                    Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
//                });
//            }
//        });
//    }
//
////    private String callGeminiAPI(String jobTitle, String company, String jobDescription,
////                                 String experience, String fullName, String skills) throws Exception {
////
////        // Use the correct API endpoint from ApiConfig
////        String apiUrl = ApiConfig.getFullApiUrl();
////
////        Log.d(TAG, "Calling Gemini API: " + apiUrl.substring(0, Math.min(100, apiUrl.length())) + "...");
////
////        URL url = new URL(apiUrl);
////        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
////
////        // Set timeouts
////        conn.setConnectTimeout(ApiConfig.CONNECT_TIMEOUT);
////        conn.setReadTimeout(ApiConfig.READ_TIMEOUT);
////
////        conn.setRequestMethod("POST");
////        conn.setRequestProperty("Content-Type", "application/json");
////        conn.setDoOutput(true);
////
////        // Build the prompt
////        StringBuilder prompt = new StringBuilder();
////        prompt.append("Write a professional, compelling cover letter for the following job application:\n\n");
////        prompt.append("Applicant Name: ").append(fullName).append("\n");
////        prompt.append("Job Title: ").append(jobTitle).append("\n");
////        prompt.append("Company: ").append(company).append("\n");
////
////        if (!skills.isEmpty()) {
////            prompt.append("Skills: ").append(skills).append("\n");
////        }
////
////        if (!jobDescription.isEmpty()) {
////            prompt.append("Job Description: ").append(jobDescription).append("\n");
////        }
////
////        if (!experience.isEmpty()) {
////            prompt.append("Relevant Experience: ").append(experience).append("\n");
////        }
////
////        prompt.append("\nPlease write a compelling, professional cover letter that:\n");
////        prompt.append("1. Shows genuine enthusiasm for the role and company\n");
////        prompt.append("2. Highlights relevant skills and experience\n");
////        prompt.append("3. Explains why the candidate is a great fit\n");
////        prompt.append("4. Maintains a professional yet personable tone\n");
////        prompt.append("5. Is 3-4 paragraphs long (250-400 words)\n");
////        prompt.append("6. Includes proper greeting and professional closing\n");
////        prompt.append("7. Uses [Your Name] placeholder where the name would appear\n");
////        prompt.append("\nFormat it as a complete cover letter ready to send.");
////
////        // Create Gemini API JSON payload (correct format for Gemini 2.0)
////        JSONObject json = new JSONObject();
////        JSONArray contents = new JSONArray();
////        JSONObject content = new JSONObject();
////        JSONArray parts = new JSONArray();
////        JSONObject part = new JSONObject();
////
////        part.put("text", prompt.toString());
////        parts.put(part);
////        content.put("parts", parts);
////        contents.put(content);
////        json.put("contents", contents);
////
////        // Configure generation settings using ApiConfig values
////        JSONObject generationConfig = new JSONObject();
////        generationConfig.put("temperature", ApiConfig.TEMPERATURE);
////        generationConfig.put("topK", ApiConfig.TOP_K);
////        generationConfig.put("topP", ApiConfig.TOP_P);
////        generationConfig.put("maxOutputTokens", ApiConfig.MAX_OUTPUT_TOKENS);
////        json.put("generationConfig", generationConfig);
////
////        Log.d(TAG, "Request payload: " + json.toString());
////
////        // Send request
////        try (OutputStream os = conn.getOutputStream()) {
////            byte[] input = json.toString().getBytes("utf-8");
////            os.write(input, 0, input.length);
////        }
////
////        // Read response
////        int responseCode = conn.getResponseCode();
////        Log.d(TAG, "Response code: " + responseCode);
////
////        if (responseCode == HttpURLConnection.HTTP_OK) {
////            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"));
////            StringBuilder response = new StringBuilder();
////            String responseLine;
////            while ((responseLine = br.readLine()) != null) {
////                response.append(responseLine.trim());
////            }
////
////            Log.d(TAG, "Raw response: " + response.toString());
////
////            // Parse Gemini response
////            JSONObject jsonResponse = new JSONObject(response.toString());
////
////            // Check if the response has the expected structure
////            if (!jsonResponse.has("candidates")) {
////                throw new Exception("Invalid API response: missing 'candidates' field");
////            }
////
////            JSONArray candidates = jsonResponse.getJSONArray("candidates");
////            if (candidates.length() == 0) {
////                throw new Exception("No candidates in API response");
////            }
////
////            JSONObject firstCandidate = candidates.getJSONObject(0);
////            JSONObject contentObj = firstCandidate.getJSONObject("content");
////            JSONArray partsArray = contentObj.getJSONArray("parts");
////            String generatedText = partsArray.getJSONObject(0).getString("text");
////
////            // Replace placeholder with actual name
////            generatedText = generatedText.replace("[Your Name]", fullName);
////
////            return generatedText;
////        } else {
////            // Read error response
////            BufferedReader br = new BufferedReader(
////                    new InputStreamReader(
////                            conn.getErrorStream() != null ? conn.getErrorStream() : conn.getInputStream(),
////                            "utf-8"
////                    )
////            );
////            StringBuilder errorResponse = new StringBuilder();
////            String responseLine;
////            while ((responseLine = br.readLine()) != null) {
////                errorResponse.append(responseLine.trim());
////            }
////
////            Log.e(TAG, "API Error: " + errorResponse.toString());
////
////            // Parse error message if possible
////            String errorMessage = "API Error (" + responseCode + ")";
////            try {
////                JSONObject errorJson = new JSONObject(errorResponse.toString());
////                if (errorJson.has("error")) {
////                    JSONObject error = errorJson.getJSONObject("error");
////                    if (error.has("message")) {
////                        errorMessage = error.getString("message");
////                    }
////                }
////            } catch (Exception e) {
////                errorMessage += ": " + errorResponse.toString();
////            }
////
////            throw new Exception(errorMessage);
////        }
////    }
//
//    private void generateCoverLetterWithAI(String jobTitle, String company, String jobDescription, String experience) {
//        Dialog progressDialog = new Dialog(requireContext());
//        progressDialog.setContentView(R.layout.dialog_generating_progress);
//        progressDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
//        progressDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
//        progressDialog.setCancelable(false);
//        progressDialog.show();
//
//        SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
//        String fullName = sharedPref.getString("fullName", "Applicant");
//        String skills = sharedPref.getString("skills", "");
//
//        // Build the prompt
//        StringBuilder prompt = new StringBuilder();
//        prompt.append("Write a professional, compelling cover letter for the following job application:\n\n");
//        prompt.append("Applicant Name: ").append(fullName).append("\n");
//        prompt.append("Job Title: ").append(jobTitle).append("\n");
//        prompt.append("Company: ").append(company).append("\n");
//
//        if (!skills.isEmpty()) {
//            prompt.append("Skills: ").append(skills).append("\n");
//        }
//        if (!jobDescription.isEmpty()) {
//            prompt.append("Job Description: ").append(jobDescription).append("\n");
//        }
//        if (!experience.isEmpty()) {
//            prompt.append("Relevant Experience: ").append(experience).append("\n");
//        }
//
//        prompt.append("\nPlease write a compelling, professional cover letter that:\n");
//        prompt.append("1. Shows genuine enthusiasm for the role and company\n");
//        prompt.append("2. Highlights relevant skills and experience\n");
//        prompt.append("3. Explains why the candidate is a great fit\n");
//        prompt.append("4. Maintains a professional yet personable tone\n");
//        prompt.append("5. Is 3-4 paragraphs long (250-400 words)\n");
//        prompt.append("6. Includes proper greeting and professional closing\n");
//        prompt.append("7. Uses [Your Name] placeholder where the name would appear\n");
//        prompt.append("\nFormat it as a complete cover letter ready to send.");
//
//        final String finalFullName = fullName;
//
//        callGeminiAPI( prompt.toString(), new GeminiApiHelper.ApiCallback() {
//            @Override
//            public void onLoading() {
//                // progressDialog already shown
//            }
//
//            @Override
//            public void onSuccess(String response) {
//                progressDialog.dismiss();
//                String coverLetter = response.replace("[Your Name]", finalFullName);
//                showCoverLetterResult(coverLetter, jobTitle, company);
//                saveApplicationToFirestore(jobTitle, company, coverLetter);
//            }
//
//            @Override
//            public void onError(String error) {
//                progressDialog.dismiss();
//                Log.e(TAG, "Error generating cover letter: " + error);
//                Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_LONG).show();
//            }
//        });
//    }
//
//    private void showCoverLetterResult(String coverLetter, String jobTitle, String company) {
//        Dialog resultDialog = new Dialog(requireContext());
//        resultDialog.setContentView(R.layout.dialog_cover_letter_result);
//        resultDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
//        resultDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
//
//        TextView tvJobInfo = resultDialog.findViewById(R.id.tv_job_info);
//        TextView tvCoverLetterText = resultDialog.findViewById(R.id.tv_cover_letter_text);
//        MaterialButton btnCopy = resultDialog.findViewById(R.id.btn_copy);
//        MaterialButton btnShare = resultDialog.findViewById(R.id.btn_share);
//        MaterialButton btnEdit = resultDialog.findViewById(R.id.btn_edit);
//        MaterialButton btnSaveDoc = resultDialog.findViewById(R.id.btn_save_doc);
//        MaterialButton btnSavePdf = resultDialog.findViewById(R.id.btn_save_pdf);
//        MaterialButton btnClose = resultDialog.findViewById(R.id.btn_close);
//
//        tvJobInfo.setText(jobTitle + " at " + company);
//        tvCoverLetterText.setText(coverLetter);
//
//        btnCopy.setOnClickListener(v -> {
//            ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
//            ClipData clip = ClipData.newPlainText("Cover Letter", coverLetter);
//            clipboard.setPrimaryClip(clip);
//            Toast.makeText(getContext(), "Cover letter copied to clipboard!", Toast.LENGTH_SHORT).show();
//        });
//
//        btnShare.setOnClickListener(v -> {
//            Intent shareIntent = new Intent(Intent.ACTION_SEND);
//            shareIntent.setType("text/plain");
//            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Cover Letter for " + jobTitle);
//            shareIntent.putExtra(Intent.EXTRA_TEXT, coverLetter);
//            startActivity(Intent.createChooser(shareIntent, "Share Cover Letter"));
//        });
//
//        btnEdit.setOnClickListener(v -> {
//            showEditCoverLetterDialog(coverLetter, jobTitle, company);
//            resultDialog.dismiss();
//        });
//
//        btnSaveDoc.setOnClickListener(v -> {
//            saveAsDOC(coverLetter, jobTitle, company);
//        });
//
//        btnSavePdf.setOnClickListener(v -> {
//            saveAsPDF(coverLetter, jobTitle, company);
//        });
//
//        btnClose.setOnClickListener(v -> resultDialog.dismiss());
//
//        resultDialog.show();
//    }
//
//    private void saveAsDOC(String coverLetter, String jobTitle, String company) {
//        try {
//            String fileName = "CoverLetter_" + sanitizeFileName(jobTitle) + "_" +
//                    sanitizeFileName(company) + "_" + System.currentTimeMillis() + ".txt";
//
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//                // For Android 10 and above - use MediaStore
//                ContentValues values = new ContentValues();
//                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
//                values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
//                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/CareerCraft");
//
//                Uri uri = requireContext().getContentResolver().insert(
//                        MediaStore.Files.getContentUri("external"), values);
//
//                if (uri != null) {
//                    try (FileOutputStream fos = (FileOutputStream) requireContext()
//                            .getContentResolver().openOutputStream(uri)) {
//                        if (fos != null) {
//                            fos.write(formatCoverLetterDocument(coverLetter, jobTitle, company).getBytes());
//                            Toast.makeText(getContext(), "✅ Saved to Documents/CareerCraft", Toast.LENGTH_LONG).show();
//                        }
//                    }
//                }
//            } else {
//                // For Android 9 and below
//                File documentsDir = new File(Environment.getExternalStoragePublicDirectory(
//                        Environment.DIRECTORY_DOCUMENTS), "CareerCraft");
//
//                if (!documentsDir.exists()) {
//                    documentsDir.mkdirs();
//                }
//
//                File file = new File(documentsDir, fileName);
//                try (FileOutputStream fos = new FileOutputStream(file)) {
//                    fos.write(formatCoverLetterDocument(coverLetter, jobTitle, company).getBytes());
//                    Toast.makeText(getContext(), "✅ Saved to Documents/CareerCraft", Toast.LENGTH_LONG).show();
//                }
//            }
//        } catch (Exception e) {
//            Log.e(TAG, "Error saving DOC", e);
//            Toast.makeText(getContext(), "❌ Error saving document: " + e.getMessage(),
//                    Toast.LENGTH_LONG).show();
//        }
//    }
//
//    private void saveAsPDF(String coverLetter, String jobTitle, String company) {
//        try {
//            String fileName = "CoverLetter_" + sanitizeFileName(jobTitle) + "_" +
//                    sanitizeFileName(company) + "_" + System.currentTimeMillis() + ".pdf";
//
//            // Create PDF document
//            PdfDocument pdfDocument = new PdfDocument();
//            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4 size
//            PdfDocument.Page page = pdfDocument.startPage(pageInfo);
//
//            android.graphics.Canvas canvas = page.getCanvas();
//            android.graphics.Paint paint = new android.graphics.Paint();
//            paint.setTextSize(12);
//            paint.setColor(android.graphics.Color.BLACK);
//
//            // Format and draw text
//            String formattedText = formatCoverLetterDocument(coverLetter, jobTitle, company);
//            drawMultilineText(canvas, formattedText, 40, 40, 515, paint);
//
//            pdfDocument.finishPage(page);
//
//            // Save PDF
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//                // For Android 10 and above
//                ContentValues values = new ContentValues();
//                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
//                values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
//                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/CareerCraft");
//
//                Uri uri = requireContext().getContentResolver().insert(
//                        MediaStore.Files.getContentUri("external"), values);
//
//                if (uri != null) {
//                    try (FileOutputStream fos = (FileOutputStream) requireContext()
//                            .getContentResolver().openOutputStream(uri)) {
//                        pdfDocument.writeTo(fos);
//                        Toast.makeText(getContext(), "✅ PDF saved to Documents/CareerCraft", Toast.LENGTH_LONG).show();
//                    }
//                }
//            } else {
//                // For Android 9 and below
//                File documentsDir = new File(Environment.getExternalStoragePublicDirectory(
//                        Environment.DIRECTORY_DOCUMENTS), "CareerCraft");
//
//                if (!documentsDir.exists()) {
//                    documentsDir.mkdirs();
//                }
//
//                File file = new File(documentsDir, fileName);
//                try (FileOutputStream fos = new FileOutputStream(file)) {
//                    pdfDocument.writeTo(fos);
//                    Toast.makeText(getContext(), "✅ PDF saved to Documents/CareerCraft", Toast.LENGTH_LONG).show();
//                }
//            }
//
//            pdfDocument.close();
//
//        } catch (Exception e) {
//            Log.e(TAG, "Error saving PDF", e);
//            Toast.makeText(getContext(), "❌ Error saving PDF: " + e.getMessage(),
//                    Toast.LENGTH_LONG).show();
//        }
//    }
//
//    private String formatCoverLetterDocument(String coverLetter, String jobTitle, String company) {
//        SimpleDateFormat sdf = new SimpleDateFormat("MMMM d, yyyy", Locale.getDefault());
//        String date = sdf.format(new Date());
//
//        return date + "\n\n" +
//                company + "\n" +
//                "Re: Application for " + jobTitle + "\n\n" +
//                coverLetter + "\n\n" +
//                "Sincerely,\n" +
//                "[Your Signature]";
//    }
//
//    private String sanitizeFileName(String name) {
//        return name.replaceAll("[^a-zA-Z0-9.-]", "_");
//    }
//
//    private void drawMultilineText(android.graphics.Canvas canvas, String text,
//                                   float x, float y, float maxWidth, android.graphics.Paint paint) {
//        String[] lines = text.split("\n");
//        float lineHeight = paint.getTextSize() + 8;
//        float currentY = y;
//
//        for (String line : lines) {
//            if (line.isEmpty()) {
//                currentY += lineHeight;
//                continue;
//            }
//
//            // Word wrap
//            String[] words = line.split(" ");
//            StringBuilder currentLine = new StringBuilder();
//
//            for (String word : words) {
//                String testLine = currentLine.length() == 0 ? word : currentLine + " " + word;
//                float textWidth = paint.measureText(testLine);
//
//                if (textWidth > maxWidth && currentLine.length() > 0) {
//                    canvas.drawText(currentLine.toString(), x, currentY, paint);
//                    currentY += lineHeight;
//                    currentLine = new StringBuilder(word);
//                } else {
//                    currentLine = new StringBuilder(testLine);
//                }
//            }
//
//            if (currentLine.length() > 0) {
//                canvas.drawText(currentLine.toString(), x, currentY, paint);
//                currentY += lineHeight;
//            }
//        }
//    }
//
//    private void showEditCoverLetterDialog(String originalText, String jobTitle, String company) {
//        Dialog editDialog = new Dialog(requireContext());
//        editDialog.setContentView(R.layout.dialog_edit_cover_letter);
//        editDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
//        editDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
//
//        TextView tvJobInfo = editDialog.findViewById(R.id.tv_job_info_edit);
//        EditText etCoverLetter = editDialog.findViewById(R.id.et_cover_letter);
//        TextView tvCharCount = editDialog.findViewById(R.id.tv_char_count);
//        MaterialButton btnSave = editDialog.findViewById(R.id.btn_save);
//        MaterialButton btnCancel = editDialog.findViewById(R.id.btn_cancel_edit);
//
//        tvJobInfo.setText(jobTitle + " at " + company);
//        etCoverLetter.setText(originalText);
//        tvCharCount.setText(originalText.length() + " characters");
//
//        etCoverLetter.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
//
//            @Override
//            public void onTextChanged(CharSequence s, int start, int before, int count) {
//                tvCharCount.setText(s.length() + " characters");
//            }
//
//            @Override
//            public void afterTextChanged(Editable s) {}
//        });
//
//        btnSave.setOnClickListener(v -> {
//            String editedText = etCoverLetter.getText().toString();
//            showCoverLetterResult(editedText, jobTitle, company);
//            editDialog.dismiss();
//        });
//
//        btnCancel.setOnClickListener(v -> editDialog.dismiss());
//
//        editDialog.show();
//    }
//
//    private void saveApplicationToFirestore(String jobTitle, String company, String coverLetter) {
//        if (mAuth.getCurrentUser() == null) return;
//
//        String uid = mAuth.getCurrentUser().getUid();
//        Map<String, Object> application = new HashMap<>();
//        application.put("userId", uid);
//        application.put("jobTitle", jobTitle);
//        application.put("company", company);
//        application.put("coverLetter", coverLetter);
//        application.put("timestamp", System.currentTimeMillis());
//        application.put("status", "draft");
//
//        db.collection("applications")
//                .add(application)
//                .addOnSuccessListener(documentReference -> {
//                    Toast.makeText(getContext(), "Application saved!", Toast.LENGTH_SHORT).show();
//                    loadRecentApplications();
//                })
//                .addOnFailureListener(e -> {
//                    Toast.makeText(getContext(), "Failed to save application", Toast.LENGTH_SHORT).show();
//                });
//    }
//
//    private void loadRecentApplications() {
//        if (mAuth.getCurrentUser() == null) {
//            showNoApplicationsMessage();
//            return;
//        }
//
//        String uid = mAuth.getCurrentUser().getUid();
//
//        db.collection("applications")
//                .whereEqualTo("userId", uid)
//                .orderBy("timestamp", Query.Direction.DESCENDING)
//                .limit(5)
//                .get()
//                .addOnSuccessListener(queryDocumentSnapshots -> {
//                    applicationsContainer.removeAllViews();
//
//                    if (queryDocumentSnapshots.isEmpty()) {
//                        showNoApplicationsMessage();
//                        return;
//                    }
//
//                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
//                        String jobTitle = document.getString("jobTitle");
//                        String company = document.getString("company");
//                        String coverLetter = document.getString("coverLetter");
//                        Long timestamp = document.getLong("timestamp");
//
//                        if (jobTitle != null && company != null && timestamp != null) {
//                            addApplicationCard(jobTitle, company, timestamp, coverLetter);
//                        }
//                    }
//                })
//                .addOnFailureListener(e -> {
//                    Toast.makeText(getContext(), "Error loading applications", Toast.LENGTH_SHORT).show();
//                    showNoApplicationsMessage();
//                });
//    }
//
//    private void addApplicationCard(String jobTitle, String company, long timestamp, String coverLetter) {
//        LayoutInflater inflater = LayoutInflater.from(getContext());
//        View cardView = inflater.inflate(R.layout.item_application_card, applicationsContainer, false);
//
//        TextView tvJobTitle = cardView.findViewById(R.id.tv_job_title);
//        TextView tvCompany = cardView.findViewById(R.id.tv_company);
//        TextView tvTimeAgo = cardView.findViewById(R.id.tv_time_ago);
//
//        tvJobTitle.setText(jobTitle);
//        tvCompany.setText(company);
//        tvTimeAgo.setText(getTimeAgo(timestamp));
//
//        cardView.setOnClickListener(v -> {
//            if (coverLetter != null) {
//                showCoverLetterResult(coverLetter, jobTitle, company);
//            }
//        });
//
//        applicationsContainer.addView(cardView);
//    }
//
//    private void showNoApplicationsMessage() {
//        applicationsContainer.removeAllViews();
//
//        TextView noAppsText = new TextView(getContext());
//        noAppsText.setText("📝 No applications yet. Create your first cover letter!");
//        noAppsText.setTextSize(14);
//        noAppsText.setTextColor(getResources().getColor(android.R.color.darker_gray));
//        noAppsText.setPadding(20, 20, 20, 20);
//        noAppsText.setGravity(android.view.Gravity.CENTER);
//
//        applicationsContainer.addView(noAppsText);
//    }
//
//    private String getTimeAgo(long timestamp) {
//        long now = System.currentTimeMillis();
//        long diff = now - timestamp;
//
//        long seconds = diff / 1000;
//        long minutes = seconds / 60;
//        long hours = minutes / 60;
//        long days = hours / 24;
//        long weeks = days / 7;
//
//        if (seconds < 60) {
//            return "Just now";
//        } else if (minutes < 60) {
//            return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";
//        } else if (hours < 24) {
//            return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
//        } else if (days < 7) {
//            return days + " day" + (days > 1 ? "s" : "") + " ago";
//        } else if (weeks < 4) {
//            return weeks + " week" + (weeks > 1 ? "s" : "") + " ago";
//        } else {
//            SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
//            return sdf.format(new Date(timestamp));
//        }
//    }
//
//    private void viewAllApplications() {
//        Toast.makeText(getContext(), "Viewing all applications...", Toast.LENGTH_SHORT).show();
//        // TODO: Navigate to full applications list
//    }
//
//    @Override
//    public void onResume() {
//        super.onResume();
//        loadRecentApplications();
//    }
//
//    @Override
//    public void onDestroyView() {
//        super.onDestroyView();
//        if (executorService != null) {
//            executorService.shutdown();
//        }
//    }
//}

package com.example.careercraft.fragments;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.content.ContentValues;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.careercraft.R;
import com.example.careercraft.utils.GeminiApiHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CoverLetterFragment extends Fragment {

    private static final String TAG = "CoverLetterFragment";

    private TextView tvUserName, tvUserSkills;
    private Button btnGenerateCoverLetter, btnViewAllApplications;
    private LinearLayout applicationsContainer;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cover_letter, container, false);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvUserName = view.findViewById(R.id.tv_user_name);
        tvUserSkills = view.findViewById(R.id.tv_user_skills);
        btnGenerateCoverLetter = view.findViewById(R.id.btn_generate_cover_letter);
        btnViewAllApplications = view.findViewById(R.id.btn_view_all_applications);
        applicationsContainer = view.findViewById(R.id.applications_container);

        loadUserDataFromFirebase();
        loadRecentApplications();

        btnGenerateCoverLetter.setOnClickListener(v -> showCoverLetterDialog());
        btnViewAllApplications.setOnClickListener(v -> viewAllApplications());

        return view;
    }

    private void loadUserDataFromFirebase() {
        SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
        String cachedName = sharedPref.getString("fullName", null);

        if (cachedName != null && !cachedName.isEmpty()) {
            tvUserName.setText(cachedName);
            loadUserSkills();
        }

        if (mAuth.getCurrentUser() != null) {
            String uid = mAuth.getCurrentUser().getUid();

            db.collection("users").document(uid)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String fullName = documentSnapshot.getString("fullName");
                            String email = documentSnapshot.getString("email");

                            if (fullName != null) {
                                tvUserName.setText(fullName);

                                SharedPreferences.Editor editor = sharedPref.edit();
                                editor.putString("fullName", fullName);
                                if (email != null) {
                                    editor.putString("email", email);
                                }
                                editor.apply();
                            }

                            loadUserSkills();
                        } else {
                            if (cachedName == null) tvUserName.setText("User");
                        }
                    })
                    .addOnFailureListener(e -> {
                        if (cachedName == null) tvUserName.setText("User");
                    });
        } else {
            tvUserName.setText(cachedName != null ? cachedName : "User");
        }
    }

    private void loadUserSkills() {
        SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
        String skills = sharedPref.getString("skills", "React, TypeScript, Node.js, Team Lead");
        tvUserSkills.setText(skills);
    }

    private void showCoverLetterDialog() {
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_cover_letter_generator);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextInputEditText etJobTitle = dialog.findViewById(R.id.et_job_title);
        TextInputEditText etCompany = dialog.findViewById(R.id.et_company);
        TextInputEditText etJobDescription = dialog.findViewById(R.id.et_job_description);
        TextInputEditText etYourExperience = dialog.findViewById(R.id.et_your_experience);
        MaterialButton btnGenerate = dialog.findViewById(R.id.btn_generate);
        MaterialButton btnCancel = dialog.findViewById(R.id.btn_cancel);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnGenerate.setOnClickListener(v -> {
            String jobTitle = etJobTitle.getText().toString().trim();
            String company = etCompany.getText().toString().trim();
            String jobDescription = etJobDescription.getText().toString().trim();
            String experience = etYourExperience.getText().toString().trim();

            if (jobTitle.isEmpty() || company.isEmpty()) {
                Toast.makeText(getContext(), "Please fill in Job Title and Company", Toast.LENGTH_SHORT).show();
                return;
            }

            dialog.dismiss();
            generateCoverLetterWithAI(jobTitle, company, jobDescription, experience);
        });

        dialog.show();
    }

    private void generateCoverLetterWithAI(String jobTitle, String company, String jobDescription, String experience) {
        Dialog progressDialog = new Dialog(requireContext());
        progressDialog.setContentView(R.layout.dialog_generating_progress);
        progressDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        progressDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        progressDialog.setCancelable(false);
        progressDialog.show();

        SharedPreferences sharedPref = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
        String fullName = sharedPref.getString("fullName", "Applicant");
        String skills = sharedPref.getString("skills", "");

        StringBuilder prompt = new StringBuilder();
        prompt.append("Write a professional, compelling cover letter for the following job application:\n\n");
        prompt.append("Applicant Name: ").append(fullName).append("\n");
        prompt.append("Job Title: ").append(jobTitle).append("\n");
        prompt.append("Company: ").append(company).append("\n");

        if (!skills.isEmpty()) {
            prompt.append("Skills: ").append(skills).append("\n");
        }
        if (!jobDescription.isEmpty()) {
            prompt.append("Job Description: ").append(jobDescription).append("\n");
        }
        if (!experience.isEmpty()) {
            prompt.append("Relevant Experience: ").append(experience).append("\n");
        }

        prompt.append("\nPlease write a compelling, professional cover letter that:\n");
        prompt.append("1. Shows genuine enthusiasm for the role and company\n");
        prompt.append("2. Highlights relevant skills and experience\n");
        prompt.append("3. Explains why the candidate is a great fit\n");
        prompt.append("4. Maintains a professional yet personable tone\n");
        prompt.append("5. Is 3-4 paragraphs long (250-400 words)\n");
        prompt.append("6. Includes proper greeting and professional closing\n");
        prompt.append("7. Uses [Your Name] placeholder where the name would appear\n");
        prompt.append("\nFormat it as a complete cover letter ready to send.");

        final String finalFullName = fullName;

        GeminiApiHelper.callGeminiAPI(requireContext(), prompt.toString(), new GeminiApiHelper.ApiCallback() {
            @Override
            public void onLoading() {
                // progressDialog already shown
            }

            @Override
            public void onSuccess(String response) {
                progressDialog.dismiss();
                String coverLetter = response.replace("[Your Name]", finalFullName);
                showCoverLetterResult(coverLetter, jobTitle, company);
                saveApplicationToFirestore(jobTitle, company, coverLetter);
            }

            @Override
            public void onError(String error) {
                progressDialog.dismiss();
                Log.e(TAG, "Error generating cover letter: " + error);
                Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showCoverLetterResult(String coverLetter, String jobTitle, String company) {
        Dialog resultDialog = new Dialog(requireContext());
        resultDialog.setContentView(R.layout.dialog_cover_letter_result);
        resultDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        resultDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextView tvJobInfo = resultDialog.findViewById(R.id.tv_job_info);
        TextView tvCoverLetterText = resultDialog.findViewById(R.id.tv_cover_letter_text);
        MaterialButton btnCopy = resultDialog.findViewById(R.id.btn_copy);
        MaterialButton btnShare = resultDialog.findViewById(R.id.btn_share);
        MaterialButton btnEdit = resultDialog.findViewById(R.id.btn_edit);
        MaterialButton btnSaveDoc = resultDialog.findViewById(R.id.btn_save_doc);
        MaterialButton btnSavePdf = resultDialog.findViewById(R.id.btn_save_pdf);
        MaterialButton btnClose = resultDialog.findViewById(R.id.btn_close);

        tvJobInfo.setText(jobTitle + " at " + company);
        tvCoverLetterText.setText(coverLetter);

        btnCopy.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Cover Letter", coverLetter);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(getContext(), "Cover letter copied to clipboard!", Toast.LENGTH_SHORT).show();
        });

        btnShare.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Cover Letter for " + jobTitle);
            shareIntent.putExtra(Intent.EXTRA_TEXT, coverLetter);
            startActivity(Intent.createChooser(shareIntent, "Share Cover Letter"));
        });

        btnEdit.setOnClickListener(v -> {
            showEditCoverLetterDialog(coverLetter, jobTitle, company);
            resultDialog.dismiss();
        });

        btnSaveDoc.setOnClickListener(v -> saveAsDOC(coverLetter, jobTitle, company));
        btnSavePdf.setOnClickListener(v -> saveAsPDF(coverLetter, jobTitle, company));
        btnClose.setOnClickListener(v -> resultDialog.dismiss());

        resultDialog.show();
    }

    private void saveAsDOC(String coverLetter, String jobTitle, String company) {
        try {
            String fileName = "CoverLetter_" + sanitizeFileName(jobTitle) + "_" +
                    sanitizeFileName(company) + "_" + System.currentTimeMillis() + ".txt";

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/CareerCraft");

                Uri uri = requireContext().getContentResolver().insert(
                        MediaStore.Files.getContentUri("external"), values);

                if (uri != null) {
                    try (FileOutputStream fos = (FileOutputStream) requireContext()
                            .getContentResolver().openOutputStream(uri)) {
                        if (fos != null) {
                            fos.write(formatCoverLetterDocument(coverLetter, jobTitle, company).getBytes());
                            Toast.makeText(getContext(), "✅ Saved to Documents/CareerCraft", Toast.LENGTH_LONG).show();
                        }
                    }
                }
            } else {
                File documentsDir = new File(Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOCUMENTS), "CareerCraft");
                if (!documentsDir.exists()) documentsDir.mkdirs();

                File file = new File(documentsDir, fileName);
                try (FileOutputStream fos = new FileOutputStream(file)) {
                    fos.write(formatCoverLetterDocument(coverLetter, jobTitle, company).getBytes());
                    Toast.makeText(getContext(), "✅ Saved to Documents/CareerCraft", Toast.LENGTH_LONG).show();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving DOC", e);
            Toast.makeText(getContext(), "❌ Error saving document: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void saveAsPDF(String coverLetter, String jobTitle, String company) {
        try {
            String fileName = "CoverLetter_" + sanitizeFileName(jobTitle) + "_" +
                    sanitizeFileName(company) + "_" + System.currentTimeMillis() + ".pdf";

            PdfDocument pdfDocument = new PdfDocument();
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
            PdfDocument.Page page = pdfDocument.startPage(pageInfo);

            android.graphics.Canvas canvas = page.getCanvas();
            android.graphics.Paint paint = new android.graphics.Paint();
            paint.setTextSize(12);
            paint.setColor(android.graphics.Color.BLACK);

            String formattedText = formatCoverLetterDocument(coverLetter, jobTitle, company);
            drawMultilineText(canvas, formattedText, 40, 40, 515, paint);

            pdfDocument.finishPage(page);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/CareerCraft");

                Uri uri = requireContext().getContentResolver().insert(
                        MediaStore.Files.getContentUri("external"), values);

                if (uri != null) {
                    try (FileOutputStream fos = (FileOutputStream) requireContext()
                            .getContentResolver().openOutputStream(uri)) {
                        pdfDocument.writeTo(fos);
                        Toast.makeText(getContext(), "✅ PDF saved to Documents/CareerCraft", Toast.LENGTH_LONG).show();
                    }
                }
            } else {
                File documentsDir = new File(Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOCUMENTS), "CareerCraft");
                if (!documentsDir.exists()) documentsDir.mkdirs();

                File file = new File(documentsDir, fileName);
                try (FileOutputStream fos = new FileOutputStream(file)) {
                    pdfDocument.writeTo(fos);
                    Toast.makeText(getContext(), "✅ PDF saved to Documents/CareerCraft", Toast.LENGTH_LONG).show();
                }
            }

            pdfDocument.close();

        } catch (Exception e) {
            Log.e(TAG, "Error saving PDF", e);
            Toast.makeText(getContext(), "❌ Error saving PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private String formatCoverLetterDocument(String coverLetter, String jobTitle, String company) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM d, yyyy", Locale.getDefault());
        String date = sdf.format(new Date());

        return date + "\n\n" +
                company + "\n" +
                "Re: Application for " + jobTitle + "\n\n" +
                coverLetter + "\n\n" +
                "Sincerely,\n" +
                "[Your Signature]";
    }

    private String sanitizeFileName(String name) {
        return name.replaceAll("[^a-zA-Z0-9.-]", "_");
    }

    private void drawMultilineText(android.graphics.Canvas canvas, String text,
                                   float x, float y, float maxWidth, android.graphics.Paint paint) {
        String[] lines = text.split("\n");
        float lineHeight = paint.getTextSize() + 8;
        float currentY = y;

        for (String line : lines) {
            if (line.isEmpty()) {
                currentY += lineHeight;
                continue;
            }

            String[] words = line.split(" ");
            StringBuilder currentLine = new StringBuilder();

            for (String word : words) {
                String testLine = currentLine.length() == 0 ? word : currentLine + " " + word;
                float textWidth = paint.measureText(testLine);

                if (textWidth > maxWidth && currentLine.length() > 0) {
                    canvas.drawText(currentLine.toString(), x, currentY, paint);
                    currentY += lineHeight;
                    currentLine = new StringBuilder(word);
                } else {
                    currentLine = new StringBuilder(testLine);
                }
            }

            if (currentLine.length() > 0) {
                canvas.drawText(currentLine.toString(), x, currentY, paint);
                currentY += lineHeight;
            }
        }
    }

    private void showEditCoverLetterDialog(String originalText, String jobTitle, String company) {
        Dialog editDialog = new Dialog(requireContext());
        editDialog.setContentView(R.layout.dialog_edit_cover_letter);
        editDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        editDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextView tvJobInfo = editDialog.findViewById(R.id.tv_job_info_edit);
        EditText etCoverLetter = editDialog.findViewById(R.id.et_cover_letter);
        TextView tvCharCount = editDialog.findViewById(R.id.tv_char_count);
        MaterialButton btnSave = editDialog.findViewById(R.id.btn_save);
        MaterialButton btnCancel = editDialog.findViewById(R.id.btn_cancel_edit);

        tvJobInfo.setText(jobTitle + " at " + company);
        etCoverLetter.setText(originalText);
        tvCharCount.setText(originalText.length() + " characters");

        etCoverLetter.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvCharCount.setText(s.length() + " characters");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnSave.setOnClickListener(v -> {
            String editedText = etCoverLetter.getText().toString();
            showCoverLetterResult(editedText, jobTitle, company);
            editDialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> editDialog.dismiss());
        editDialog.show();
    }

    private void saveApplicationToFirestore(String jobTitle, String company, String coverLetter) {
        if (mAuth.getCurrentUser() == null) return;

        String uid = mAuth.getCurrentUser().getUid();
        Map<String, Object> application = new HashMap<>();
        application.put("userId", uid);
        application.put("jobTitle", jobTitle);
        application.put("company", company);
        application.put("coverLetter", coverLetter);
        application.put("timestamp", System.currentTimeMillis());
        application.put("status", "draft");

        db.collection("applications")
                .add(application)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(getContext(), "Application saved!", Toast.LENGTH_SHORT).show();
                    loadRecentApplications();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Failed to save application", Toast.LENGTH_SHORT).show()
                );
    }

    private void loadRecentApplications() {
        if (mAuth.getCurrentUser() == null) {
            showNoApplicationsMessage();
            return;
        }

        String uid = mAuth.getCurrentUser().getUid();

        db.collection("applications")
                .whereEqualTo("userId", uid)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(5)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    applicationsContainer.removeAllViews();

                    if (queryDocumentSnapshots.isEmpty()) {
                        showNoApplicationsMessage();
                        return;
                    }

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String jobTitle = document.getString("jobTitle");
                        String company = document.getString("company");
                        String coverLetter = document.getString("coverLetter");
                        Long timestamp = document.getLong("timestamp");

                        if (jobTitle != null && company != null && timestamp != null) {
                            addApplicationCard(jobTitle, company, timestamp, coverLetter);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error loading applications", Toast.LENGTH_SHORT).show();
                    showNoApplicationsMessage();
                });
    }

    private void addApplicationCard(String jobTitle, String company, long timestamp, String coverLetter) {
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View cardView = inflater.inflate(R.layout.item_application_card, applicationsContainer, false);

        TextView tvJobTitle = cardView.findViewById(R.id.tv_job_title);
        TextView tvCompany = cardView.findViewById(R.id.tv_company);
        TextView tvTimeAgo = cardView.findViewById(R.id.tv_time_ago);

        tvJobTitle.setText(jobTitle);
        tvCompany.setText(company);
        tvTimeAgo.setText(getTimeAgo(timestamp));

        cardView.setOnClickListener(v -> {
            if (coverLetter != null) {
                showCoverLetterResult(coverLetter, jobTitle, company);
            }
        });

        applicationsContainer.addView(cardView);
    }

    private void showNoApplicationsMessage() {
        applicationsContainer.removeAllViews();

        TextView noAppsText = new TextView(getContext());
        noAppsText.setText("📝 No applications yet. Create your first cover letter!");
        noAppsText.setTextSize(14);
        noAppsText.setTextColor(getResources().getColor(android.R.color.darker_gray));
        noAppsText.setPadding(20, 20, 20, 20);
        noAppsText.setGravity(android.view.Gravity.CENTER);

        applicationsContainer.addView(noAppsText);
    }

    private String getTimeAgo(long timestamp) {
        long now = System.currentTimeMillis();
        long diff = now - timestamp;

        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        long weeks = days / 7;

        if (seconds < 60) return "Just now";
        else if (minutes < 60) return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";
        else if (hours < 24) return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        else if (days < 7) return days + " day" + (days > 1 ? "s" : "") + " ago";
        else if (weeks < 4) return weeks + " week" + (weeks > 1 ? "s" : "") + " ago";
        else {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
            return sdf.format(new Date(timestamp));
        }
    }

    private void viewAllApplications() {
        Toast.makeText(getContext(), "Viewing all applications...", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadRecentApplications();
    }
}