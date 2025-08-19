package com.example.job_portal.activities;



import android.content.Intent;

import android.content.SharedPreferences;
import android.os.Bundle;

import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.utils.SessionManager;

public class ApplyActivity extends AppCompatActivity {
    TextView tvJobTitle;
    EditText etCoverLetter, etObjective, etName, etMotherName, etFatherName, etPhone,
            etPresentAddress, etPermanentAddress, etEducation, etSkill,
            etExperience, etCurrentPosition, etProjectUrl;
    Button btnSubmitApplication;

    String jobseekerEmail;
    int jobId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_apply);

//        SessionManager session = new SessionManager(this);
//        String email = session.getUserEmail();
//        String role = session.getUserRole();
        SharedPreferences sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE);
        String email = sharedPreferences.getString("email", null);
        String role = sharedPreferences.getString("role", null);


        Intent intent = getIntent();
        jobId = intent.getIntExtra("jobId", -1);
        String jobTitle = intent.getStringExtra("jobTitle");
        jobseekerEmail = intent.getStringExtra("jobseekerEmail");

        tvJobTitle = findViewById(R.id.tvJobTitle);
        tvJobTitle.setText("Applying for: " + jobTitle);

        etCoverLetter = findViewById(R.id.etCoverLetter);
        etObjective = findViewById(R.id.etObjective);
        etName = findViewById(R.id.etName);
        etMotherName = findViewById(R.id.etMotherName);
        etFatherName = findViewById(R.id.etFatherName);
        etPhone = findViewById(R.id.etPhone);
        etPresentAddress = findViewById(R.id.etPresentAddress);
        etPermanentAddress = findViewById(R.id.etPermanentAddress);
        etEducation = findViewById(R.id.etEducation);
        etSkill = findViewById(R.id.etSkill);
        etExperience = findViewById(R.id.etExperience);
        etCurrentPosition = findViewById(R.id.etCurrentPosition);
        etProjectUrl = findViewById(R.id.etProjectUrl);
        btnSubmitApplication = findViewById(R.id.btnSubmitApplication);

        btnSubmitApplication.setOnClickListener(v -> {
            String coverLetter = etCoverLetter.getText().toString().trim();
            String objective = etObjective.getText().toString().trim();
            String name = etName.getText().toString().trim();
            String motherName = etMotherName.getText().toString().trim();
            String fatherName = etFatherName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String presentAddress = etPresentAddress.getText().toString().trim();
            String permanentAddress = etPermanentAddress.getText().toString().trim();
            String education = etEducation.getText().toString().trim();
            String skill = etSkill.getText().toString().trim();
            String experience = etExperience.getText().toString().trim();
            String currentPosition = etCurrentPosition.getText().toString().trim();
            String projectUrl = etProjectUrl.getText().toString().trim();

            if (coverLetter.isEmpty() || name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "⚠️ Required fields missing!", Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteHelper db = new SQLiteHelper(this);
            boolean applied = db.applyWithDetails(jobId, jobseekerEmail, coverLetter, objective,
                    name, motherName, fatherName, phone, presentAddress, permanentAddress,
                    education, skill, experience, currentPosition, projectUrl);

            if (applied) {
                Toast.makeText(this, "✅ Application submitted!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "⚠️ You already applied for this job.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
