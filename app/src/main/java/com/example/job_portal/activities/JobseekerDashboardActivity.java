package com.example.job_portal.activities;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.job_portal.R;

public class JobseekerDashboardActivity extends AppCompatActivity {

    Button btnViewProfile, btnEditProfile, btnDeleteProfile, btnLogout, btnBrowseJobs, btnMyApplications, btnSavedJobs;
    Button btnViewCV, btnEditCV;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_jobseeker_dashboard);



        // 🔗 Button bindings
        btnViewProfile = findViewById(R.id.btnViewProfile);
        btnEditProfile = findViewById(R.id.btnEditProfile);

        btnLogout = findViewById(R.id.btnLogout);
        btnBrowseJobs = findViewById(R.id.btnBrowseJobs);
        btnMyApplications = findViewById(R.id.btnMyApplications);
        btnSavedJobs = findViewById(R.id.btnSavedJobs);
      //  btnViewCV = findViewById(R.id.btnViewCV);
        btnEditCV = findViewById(R.id.btnEditCV);
        btnViewCV = findViewById(R.id.btnViewCV);

        Button btnAllCompanies = findViewById(R.id.btnAllCompanies);



        // 🧠 Session email read
      SharedPreferences sp = getSharedPreferences("login_session", MODE_PRIVATE);
     String email = sp.getString("email", "");


        btnViewProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, ViewProfileActivity.class); // ✅ Correct Activity
            intent.putExtra("email", email);
            startActivity(intent);
        });


        // ✏️ Edit Profile
        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, JobseekerProfileActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
        });

        btnEditCV.setOnClickListener(v -> {
            Intent intent = new Intent(this, JobseekerCVActivity.class); // Edit Activity
            intent.putExtra("email", email);
            startActivity(intent);
        });

        btnViewCV.setOnClickListener(v -> {
            Intent intent = new Intent(this, JobseekerViewCVActivity.class); // Read-only + Download
            intent.putExtra("email", email);
            startActivity(intent);
        });


//        btnViewCV.setOnClickListener(v -> {
//
//            Intent intent = new Intent(this, JobseekerCVActivity.class);
//            intent.putExtra("email", email);
//            // No need for mode, user can view and edit inside that activity
//            startActivity(intent);
//        });


        // 🚪 Logout
        btnLogout.setOnClickListener(v -> {
            sp.edit().clear().apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        btnBrowseJobs.setOnClickListener(v -> {
            Intent intent = new Intent(this, BrowseJobsActivity.class);
            startActivity(intent);
        });

        btnAllCompanies.setOnClickListener(v -> {
            Intent intent = new Intent(this, ViewAllCompanies.class);
            startActivity(intent);
        });


        btnSavedJobs.setOnClickListener(v -> {
            Intent intent = new Intent(this, SavedJobsActivity.class);
            startActivity(intent);
        });
        btnMyApplications.setOnClickListener(v -> {
            startActivity(new Intent(this, MyApplicationsActivity.class));
        });

//


    }


    }
