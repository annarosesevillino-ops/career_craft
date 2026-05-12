package com.example.careercraft.fragments;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.careercraft.R;

import java.io.OutputStream;

public class ResumeBuilderFragment extends Fragment {

    private Spinner spinnerProfession;
    private EditText etFullName, etJobTitle, etEmail, etPhone, etLinkedIn;
    private EditText etSummary, etSkills, etExperience, etEducation;
    private EditText etProjects, etAwards, etDevelopment, etLanguagesTools;
    private EditText etResumeOutput;
    private Button btnGenerateResume, btnDownloadResume, btnGetSuggestions;

    private static final int CREATE_FILE_REQUEST_CODE = 2001;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_resume_builder, container, false);

        // Initialize views
        initializeViews(view);
        setupProfessionSpinner();
        setupClickListeners();

        return view;
    }

    private void initializeViews(View view) {
        // Profession selector
        spinnerProfession = view.findViewById(R.id.spinnerProfession);

        // Contact Information
        etFullName = view.findViewById(R.id.etFullName);
        etJobTitle = view.findViewById(R.id.etJobTitle);
        etEmail = view.findViewById(R.id.etEmail);
        etPhone = view.findViewById(R.id.etPhone);
        etLinkedIn = view.findViewById(R.id.etLinkedIn);

        // Other Sections
        etSummary = view.findViewById(R.id.etSummary);
        etSkills = view.findViewById(R.id.etSkills);
        etExperience = view.findViewById(R.id.etExperience);
        etEducation = view.findViewById(R.id.etEducation);
        etProjects = view.findViewById(R.id.etProjects);
        etAwards = view.findViewById(R.id.etAwards);
        etDevelopment = view.findViewById(R.id.etDevelopment);
        etLanguagesTools = view.findViewById(R.id.etLanguagesTools);

        // Output
        etResumeOutput = view.findViewById(R.id.etResumeOutput);

        // Buttons
        btnGetSuggestions = view.findViewById(R.id.btnGetSuggestions);
        btnGenerateResume = view.findViewById(R.id.btnGenerateResume);
        btnDownloadResume = view.findViewById(R.id.btnDownloadResume);
    }

    private void setupProfessionSpinner() {
        String[] professions = {
                "Select Your Profession",
                "Information Technology / Software",
                "Healthcare / Medical",
                "Education / Teaching",
                "Business / Management",
                "Engineering (Non-IT)",
                "Sales / Marketing",
                "Finance / Accounting",
                "Human Resources",
                "Customer Service",
                "Creative / Design",
                "Hospitality / Tourism",
                "Manufacturing / Production",
                "Construction / Trades",
                "Legal / Paralegal",
                "Science / Research",
                "Social Work / Counseling",
                "Real Estate",
                "Retail / Store Management",
                "Transportation / Logistics",
                "Agriculture / Farming",
                "Other / General"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                professions
        );
        spinnerProfession.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnGetSuggestions.setOnClickListener(v -> provideProfessionSuggestions());
        btnGenerateResume.setOnClickListener(v -> generateResumeText());
        btnDownloadResume.setOnClickListener(v -> {
            if (etResumeOutput.getText().toString().trim().isEmpty()) {
                Toast.makeText(getContext(), "Generate resume first!", Toast.LENGTH_SHORT).show();
            } else {
                createFile();
            }
        });
    }

    private void provideProfessionSuggestions() {
        String profession = spinnerProfession.getSelectedItem().toString();

        if (profession.equals("Select Your Profession")) {
            Toast.makeText(getContext(), "Please select your profession first", Toast.LENGTH_SHORT).show();
            return;
        }

        ProfessionTemplate template = getProfessionTemplate(profession);

        // Update hints with profession-specific suggestions
        etSummary.setHint(template.summaryHint);
        etSkills.setHint(template.skillsHint);
        etExperience.setHint(template.experienceHint);
        etProjects.setHint(template.projectsHint);

        Toast.makeText(getContext(), "✓ Field hints updated for " + profession, Toast.LENGTH_LONG).show();
    }

    private ProfessionTemplate getProfessionTemplate(String profession) {
        switch (profession) {
            case "Information Technology / Software":
                return new ProfessionTemplate(
                        "E.g., Experienced Software Developer with 5+ years building scalable applications using modern frameworks...",
                        "E.g., Java, Python, React, SQL, AWS, Agile, Git, REST APIs, Problem-solving",
                        "E.g., Software Developer | Tech Company | 2020-Present\n• Developed microservices reducing load time by 40%\n• Led team of 4 developers",
                        "E.g., E-commerce Platform - Built full-stack app serving 10K+ users\nMobile App - Designed and deployed cross-platform application"
                );

            case "Healthcare / Medical":
                return new ProfessionTemplate(
                        "E.g., Compassionate Registered Nurse with 7 years in emergency care, specialized in patient assessment and critical care...",
                        "E.g., Patient Care, Medical Records, CPR/BLS Certified, IV Therapy, EMR Systems, Communication, Time Management",
                        "E.g., Registered Nurse | City Hospital | 2018-Present\n• Managed care for 20+ patients per shift\n• Reduced medication errors by 25%",
                        "E.g., Patient Safety Initiative - Implemented new protocol improving outcomes\nTraining Program - Trained 15 new nurses"
                );

            case "Education / Teaching":
                return new ProfessionTemplate(
                        "E.g., Dedicated Elementary School Teacher with 6 years creating engaging lesson plans and fostering student growth...",
                        "E.g., Curriculum Development, Classroom Management, Student Assessment, Google Classroom, Differentiated Instruction",
                        "E.g., 5th Grade Teacher | Public School | 2019-Present\n• Improved student reading scores by 30%\n• Managed classroom of 28 students",
                        "E.g., STEM Program - Launched after-school robotics club\nLiteracy Initiative - Created reading program for struggling students"
                );

            case "Business / Management":
                return new ProfessionTemplate(
                        "E.g., Results-driven Business Manager with 8 years leading cross-functional teams and driving revenue growth...",
                        "E.g., Strategic Planning, Team Leadership, Budget Management, Project Management, Data Analysis, Stakeholder Relations",
                        "E.g., Operations Manager | Retail Company | 2017-Present\n• Managed team of 25 employees\n• Increased revenue by 35%",
                        "E.g., Process Optimization - Reduced costs by $200K annually\nExpansion Project - Led opening of 3 new locations"
                );

            case "Engineering (Non-IT)":
                return new ProfessionTemplate(
                        "E.g., Licensed Civil Engineer with 5 years designing infrastructure projects and ensuring regulatory compliance...",
                        "E.g., AutoCAD, Project Design, Structural Analysis, Construction Management, Safety Protocols, PE License",
                        "E.g., Civil Engineer | Engineering Firm | 2019-Present\n• Designed 15+ infrastructure projects\n• Managed $5M budget",
                        "E.g., Bridge Design - Led structural design for 2-mile bridge\nRoad Reconstruction - Oversaw $3M highway project"
                );

            case "Sales / Marketing":
                return new ProfessionTemplate(
                        "E.g., Dynamic Sales Professional with 6 years exceeding quotas and building lasting client relationships...",
                        "E.g., Lead Generation, CRM (Salesforce), Negotiation, Digital Marketing, Client Relations, Market Research",
                        "E.g., Sales Manager | Tech Company | 2018-Present\n• Exceeded sales targets by 150%\n• Managed portfolio of 100+ clients",
                        "E.g., Campaign Success - Generated $2M in new business\nClient Retention - Improved retention rate to 95%"
                );

            case "Finance / Accounting":
                return new ProfessionTemplate(
                        "E.g., Detail-oriented Accountant with 7 years managing financial statements and ensuring tax compliance...",
                        "E.g., Financial Analysis, QuickBooks, Excel, Tax Preparation, Auditing, GAAP, CPA, Budgeting",
                        "E.g., Senior Accountant | Accounting Firm | 2017-Present\n• Managed accounts for 50+ clients\n• Prepared financial reports",
                        "E.g., Audit Process - Streamlined audit reducing time by 40%\nCost Savings - Identified $150K in tax savings"
                );

            case "Human Resources":
                return new ProfessionTemplate(
                        "E.g., Strategic HR Manager with 5 years in talent acquisition, employee relations, and organizational development...",
                        "E.g., Recruitment, HRIS Systems, Performance Management, Employee Relations, Training & Development, HR Compliance",
                        "E.g., HR Manager | Corporation | 2019-Present\n• Recruited 100+ employees\n• Reduced turnover by 30%",
                        "E.g., Onboarding Program - Designed program improving retention\nDiversity Initiative - Increased diverse hiring by 40%"
                );

            case "Customer Service":
                return new ProfessionTemplate(
                        "E.g., Customer-focused Service Representative with 4 years resolving issues and ensuring customer satisfaction...",
                        "E.g., Customer Relations, Problem Resolution, CRM Software, Communication, Conflict Resolution, Multitasking",
                        "E.g., Customer Service Lead | Retail Company | 2020-Present\n• Handled 50+ inquiries daily\n• Achieved 98% satisfaction rate",
                        "E.g., Service Improvement - Reduced response time by 50%\nTraining Initiative - Trained 20 new representatives"
                );

            case "Creative / Design":
                return new ProfessionTemplate(
                        "E.g., Creative Graphic Designer with 6 years crafting compelling visual content for brands and campaigns...",
                        "E.g., Adobe Creative Suite, UI/UX Design, Branding, Typography, Color Theory, Creative Direction",
                        "E.g., Graphic Designer | Agency | 2018-Present\n• Created designs for 100+ clients\n• Led rebranding for major client",
                        "E.g., Brand Identity - Designed complete brand for startup\nAdvertising Campaign - Created award-winning campaign"
                );

            case "Hospitality / Tourism":
                return new ProfessionTemplate(
                        "E.g., Hospitality Professional with 5 years delivering exceptional guest experiences in luxury hotel environments...",
                        "E.g., Guest Relations, Reservation Systems, Event Planning, Problem-solving, Multilingual, Customer Service",
                        "E.g., Hotel Manager | Luxury Hotel | 2019-Present\n• Managed team of 30 staff\n• Achieved 4.8-star rating",
                        "E.g., Guest Satisfaction - Improved ratings by 25%\nRevenue Growth - Increased bookings by 40%"
                );

            case "Manufacturing / Production":
                return new ProfessionTemplate(
                        "E.g., Production Supervisor with 7 years optimizing manufacturing processes and leading production teams...",
                        "E.g., Lean Manufacturing, Quality Control, Equipment Operation, Safety Management, Production Planning",
                        "E.g., Production Supervisor | Manufacturing Plant | 2017-Present\n• Supervised 40 production workers\n• Increased efficiency by 35%",
                        "E.g., Process Improvement - Reduced waste by 30%\nSafety Record - Achieved 500 days accident-free"
                );

            case "Construction / Trades":
                return new ProfessionTemplate(
                        "E.g., Licensed Electrician with 8 years installing and maintaining electrical systems in commercial settings...",
                        "E.g., Electrical Systems, Blueprint Reading, Safety Compliance, Troubleshooting, Licensed Electrician, Hand/Power Tools",
                        "E.g., Master Electrician | Construction Company | 2016-Present\n• Completed 200+ installations\n• Led crew of 5 electricians",
                        "E.g., Commercial Project - Wired 50-unit apartment complex\nEnergy Efficiency - Upgraded systems reducing costs 40%"
                );

            case "Legal / Paralegal":
                return new ProfessionTemplate(
                        "E.g., Experienced Paralegal with 5 years supporting attorneys with legal research and case preparation...",
                        "E.g., Legal Research, Document Preparation, Case Management, Westlaw/LexisNexis, Litigation Support, Filing",
                        "E.g., Paralegal | Law Firm | 2019-Present\n• Assisted with 50+ cases\n• Prepared legal documents and briefs",
                        "E.g., Trial Support - Provided critical support for major trial\nCase Organization - Implemented new filing system"
                );

            case "Science / Research":
                return new ProfessionTemplate(
                        "E.g., Research Scientist with PhD in Biology and 6 years conducting groundbreaking research in genetics...",
                        "E.g., Laboratory Techniques, Data Analysis, Research Design, Statistical Software (R, SPSS), Publication, Grant Writing",
                        "E.g., Research Scientist | University Lab | 2018-Present\n• Led 3 research projects\n• Published 12 peer-reviewed papers",
                        "E.g., Research Grant - Secured $500K NIH grant\nDiscovery - Identified novel genetic marker"
                );

            case "Social Work / Counseling":
                return new ProfessionTemplate(
                        "E.g., Licensed Social Worker with 5 years providing counseling and support services to vulnerable populations...",
                        "E.g., Case Management, Crisis Intervention, Counseling, Client Advocacy, Documentation, LCSW License",
                        "E.g., Social Worker | Community Center | 2019-Present\n• Managed caseload of 40 clients\n• Connected families to resources",
                        "E.g., Support Program - Created youth mentorship program\nOutreach Initiative - Expanded services to 3 new communities"
                );

            case "Real Estate":
                return new ProfessionTemplate(
                        "E.g., Licensed Real Estate Agent with 4 years helping clients buy and sell properties in competitive markets...",
                        "E.g., Property Valuation, Negotiation, Market Analysis, CRM Systems, Client Relations, Real Estate License",
                        "E.g., Real Estate Agent | Realty Company | 2020-Present\n• Closed 80+ transactions\n• Achieved $15M in sales",
                        "E.g., Sales Record - Top producer 3 years running\nClient Base - Built network of 200+ referral clients"
                );

            case "Retail / Store Management":
                return new ProfessionTemplate(
                        "E.g., Store Manager with 6 years driving sales growth and leading high-performing retail teams...",
                        "E.g., Team Leadership, Inventory Management, POS Systems, Visual Merchandising, Sales Strategy, Customer Service",
                        "E.g., Store Manager | Retail Chain | 2018-Present\n• Managed team of 15 employees\n• Increased store sales by 45%",
                        "E.g., Sales Growth - Ranked #1 store in region\nEmployee Development - Promoted 5 team members"
                );

            case "Transportation / Logistics":
                return new ProfessionTemplate(
                        "E.g., Logistics Coordinator with 5 years optimizing supply chain operations and reducing transportation costs...",
                        "E.g., Supply Chain Management, Route Planning, Inventory Control, Transportation Software, Vendor Relations",
                        "E.g., Logistics Manager | Distribution Company | 2019-Present\n• Coordinated shipments for 100+ clients\n• Reduced costs by 25%",
                        "E.g., Efficiency Project - Optimized routes saving $200K annually\nWarehouse Upgrade - Implemented new tracking system"
                );

            case "Agriculture / Farming":
                return new ProfessionTemplate(
                        "E.g., Farm Manager with 8 years overseeing crop production and implementing sustainable farming practices...",
                        "E.g., Crop Management, Equipment Operation, Soil Analysis, Irrigation Systems, Livestock Care, Organic Practices",
                        "E.g., Farm Manager | Agricultural Operation | 2016-Present\n• Managed 500-acre farm\n• Increased yield by 30%",
                        "E.g., Sustainability - Implemented organic farming methods\nExpansion - Added livestock operation increasing revenue"
                );

            default:
                return new ProfessionTemplate(
                        "E.g., Dedicated professional with proven track record of delivering results and contributing to organizational success...",
                        "E.g., Communication, Problem-solving, Teamwork, Time Management, Organization, Computer Skills, Customer Service",
                        "E.g., Job Title | Company Name | Year-Present\n• Key responsibility or achievement\n• Measurable result or contribution",
                        "E.g., Key Project - Describe project and your role\nInitiative - Describe initiative and measurable impact"
                );
        }
    }

    private static class ProfessionTemplate {
        String summaryHint;
        String skillsHint;
        String experienceHint;
        String projectsHint;

        ProfessionTemplate(String summary, String skills, String experience, String projects) {
            this.summaryHint = summary;
            this.skillsHint = skills;
            this.experienceHint = experience;
            this.projectsHint = projects;
        }
    }

    private void generateResumeText() {
        String fullName = etFullName.getText().toString().trim();
        String jobTitle = etJobTitle.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String linkedIn = etLinkedIn.getText().toString().trim();
        String summary = etSummary.getText().toString().trim();
        String skills = etSkills.getText().toString().trim();
        String experience = etExperience.getText().toString().trim();
        String education = etEducation.getText().toString().trim();
        String projects = etProjects.getText().toString().trim();
        String awards = etAwards.getText().toString().trim();
        String development = etDevelopment.getText().toString().trim();
        String languagesTools = etLanguagesTools.getText().toString().trim();

        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(getContext(), "Please fill in at least Name, Email, and Phone", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Increment resume count when resume is generated
        HomeFragment.incrementResumeCount(requireContext());

        StringBuilder resume = new StringBuilder();

        // Header with name and title
        resume.append("════════════════════════════════════════════════════════════\n");
        resume.append(fullName.toUpperCase()).append("\n");
        if (!jobTitle.isEmpty()) {
            resume.append(jobTitle).append("\n");
        }
        resume.append("════════════════════════════════════════════════════════════\n\n");

        // Contact Information
        resume.append("CONTACT INFORMATION\n");
        resume.append("────────────────────────────────────────────────────────────\n");
        resume.append("📧 Email: ").append(email).append("\n");
        resume.append("📱 Phone: ").append(phone).append("\n");
        if (!linkedIn.isEmpty()) {
            resume.append("🔗 LinkedIn/Portfolio: ").append(linkedIn).append("\n");
        }
        resume.append("\n");

        // Professional Summary
        if (!summary.isEmpty()) {
            resume.append("PROFESSIONAL SUMMARY\n");
            resume.append("────────────────────────────────────────────────────────────\n");
            resume.append(summary).append("\n\n");
        }

        // Key Skills
        if (!skills.isEmpty()) {
            resume.append("KEY SKILLS\n");
            resume.append("────────────────────────────────────────────────────────────\n");
            resume.append(skills).append("\n\n");
        }

        // Work Experience
        if (!experience.isEmpty()) {
            resume.append("WORK EXPERIENCE\n");
            resume.append("────────────────────────────────────────────────────────────\n");
            resume.append(experience).append("\n\n");
        }

        // Education
        if (!education.isEmpty()) {
            resume.append("EDUCATION\n");
            resume.append("────────────────────────────────────────────────────────────\n");
            resume.append(education).append("\n\n");
        }

        // Projects & Contributions
        if (!projects.isEmpty()) {
            resume.append("PROJECTS & CONTRIBUTIONS\n");
            resume.append("────────────────────────────────────────────────────────────\n");
            resume.append(projects).append("\n\n");
        }

        // Awards & Recognition
        if (!awards.isEmpty()) {
            resume.append("AWARDS & RECOGNITION\n");
            resume.append("────────────────────────────────────────────────────────────\n");
            resume.append(awards).append("\n\n");
        }

        // Professional Development
        if (!development.isEmpty()) {
            resume.append("PROFESSIONAL DEVELOPMENT\n");
            resume.append("────────────────────────────────────────────────────────────\n");
            resume.append(development).append("\n\n");
        }

        // Languages & Tools
        if (!languagesTools.isEmpty()) {
            resume.append("LANGUAGES & TOOLS\n");
            resume.append("────────────────────────────────────────────────────────────\n");
            resume.append(languagesTools).append("\n");
        }

        etResumeOutput.setText(resume.toString());
        Toast.makeText(getContext(), "✅ Resume generated successfully!", Toast.LENGTH_SHORT).show();
    }

    private void createFile() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/pdf");
        intent.putExtra(Intent.EXTRA_TITLE, "Professional_Resume.pdf");
        startActivityForResult(intent, CREATE_FILE_REQUEST_CODE);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CREATE_FILE_REQUEST_CODE && resultCode == getActivity().RESULT_OK) {
            if (data != null && data.getData() != null) {
                writePDF(data.getData());
            }
        }
    }

    private void writePDF(Uri uri) {
        try {
            PdfDocument pdfDocument = new PdfDocument();
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
            PdfDocument.Page page = pdfDocument.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            // Paint styles
            Paint titlePaint = new Paint();
            titlePaint.setTextSize(24);
            titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            titlePaint.setColor(0xFF000000);

            Paint headerPaint = new Paint();
            headerPaint.setTextSize(14);
            headerPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            headerPaint.setColor(0xFF000000);

            Paint bodyPaint = new Paint();
            bodyPaint.setTextSize(11);
            bodyPaint.setColor(0xFF000000);

            Paint linePaint = new Paint();
            linePaint.setColor(0xFF000000);  // Black lines
            linePaint.setStrokeWidth(2f);

            int leftMargin = 50;
            int rightMargin = 545;
            int y = 60;
            int lineHeight = 16;

            String content = etResumeOutput.getText().toString();
            String[] lines = content.split("\n");
            boolean isFirstName = true;

            for (String line : lines) {
                // Check if new page is needed
                if (y > 780) {
                    pdfDocument.finishPage(page);
                    page = pdfDocument.startPage(pageInfo);
                    canvas = page.getCanvas();
                    y = 60;
                }

                // Handle empty lines
                if (line.trim().isEmpty()) {
                    y += 10;
                    continue;
                }

                // Skip separator lines in text
                if (line.contains("═══") || line.contains("───")) {
                    continue;
                }

                // Detect section headers (all caps, reasonable length)
                if (line.equals(line.toUpperCase()) &&
                        !line.startsWith("•") &&
                        !line.startsWith("📧") &&
                        !line.startsWith("📱") &&
                        !line.startsWith("🔗") &&
                        line.length() > 3 &&
                        line.length() < 60) {

                    if (isFirstName) {
                        // Main title (name)
                        y += 5;
                        canvas.drawText(line, leftMargin, y, titlePaint);
                        y += 10;
                        isFirstName = false;
                    } else {
                        // Section headers
                        y += 18;
                        canvas.drawText(line, leftMargin, y, headerPaint);
                        y += 5;
                        // Draw line under header
                        canvas.drawLine(leftMargin, y, rightMargin, y, linePaint);
                        y += 18;
                    }
                } else {
                    // Regular content - handle text wrapping
                    String textToRender = line;
                    float textWidth = bodyPaint.measureText(textToRender);
                    float maxWidth = rightMargin - leftMargin;

                    if (textWidth > maxWidth) {
                        // Word wrap
                        String[] words = textToRender.split(" ");
                        StringBuilder currentLine = new StringBuilder();

                        for (String word : words) {
                            String testLine = currentLine.toString() + word + " ";
                            if (bodyPaint.measureText(testLine) < maxWidth) {
                                currentLine.append(word).append(" ");
                            } else {
                                // Draw current line
                                if (currentLine.length() > 0) {
                                    canvas.drawText(currentLine.toString().trim(), leftMargin, y, bodyPaint);
                                    y += lineHeight;

                                    // Check for new page
                                    if (y > 780) {
                                        pdfDocument.finishPage(page);
                                        page = pdfDocument.startPage(pageInfo);
                                        canvas = page.getCanvas();
                                        y = 60;
                                    }
                                }
                                currentLine = new StringBuilder(word).append(" ");
                            }
                        }

                        // Draw remaining text
                        if (currentLine.length() > 0) {
                            canvas.drawText(currentLine.toString().trim(), leftMargin, y, bodyPaint);
                            y += lineHeight;
                        }
                    } else {
                        // Text fits on one line
                        canvas.drawText(textToRender, leftMargin, y, bodyPaint);
                        y += lineHeight;
                    }
                }
            }

            pdfDocument.finishPage(page);

            // Write to file
            OutputStream outputStream = getActivity().getContentResolver().openOutputStream(uri);
            pdfDocument.writeTo(outputStream);
            outputStream.close();
            pdfDocument.close();

            Toast.makeText(getContext(), "✅ Professional Resume PDF saved successfully!", Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}