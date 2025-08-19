package com.example.job_portal.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;

public class RecruiterDashboardActivity extends AppCompatActivity {
    Button btnPostNewJob, btnCompanyDetails, btnViewApplicants, btnEditProfile, btnViewJobseekerCVs, btnLogout;
    private Button btnCreateProfile, btnViewProfile;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_recruiter_dashboard);

        // Initialize buttons
        btnPostNewJob = findViewById(R.id.btnPostNewJob);
        btnCompanyDetails = findViewById(R.id.btnCompanyDetails);
        btnViewApplicants = findViewById(R.id.btnViewApplicants);
        btnCreateProfile = findViewById(R.id.btnCreateProfile);
        btnViewProfile = findViewById(R.id.btnViewProfile);
        btnViewJobseekerCVs = findViewById(R.id.btnViewJobseekerCVs);
        // btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);


        btnCreateProfile.setOnClickListener(v -> {
            Intent intent = new Intent(RecruiterDashboardActivity.this, CompanyProfileActivity.class);
            startActivity(intent);
        });

        btnViewProfile.setOnClickListener(v -> {
            Intent intent = new Intent(RecruiterDashboardActivity.this, ViewCompanyProfileActivity.class);
            startActivity(intent);
        });



        // ➕ Post New Job
        btnPostNewJob.setOnClickListener(v -> {
            Intent intent = new Intent(this, PostJobActivity.class);
            startActivity(intent);
        });

        btnCompanyDetails.setOnClickListener(v -> {
            Intent intent = new Intent(this, CompanyDetailsActivity.class);

            startActivity(intent);
        });




        btnViewApplicants.setOnClickListener(v -> {
            Intent intent = new Intent(this, ViewApplicantsActivity.class);
            startActivity(intent);
        });




        btnViewJobseekerCVs.setOnClickListener(v -> {
            // Open a new activity showing list of jobseekers with their CVs
            Intent intent = new Intent(RecruiterDashboardActivity.this, JobseekerListActivity.class);
            startActivity(intent);
        });




        // 🚪 Logout
        btnLogout.setOnClickListener(v -> {
            SharedPreferences sp = getSharedPreferences("login_session", MODE_PRIVATE);
            sp.edit().clear().apply(); // Clear session
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

    }}