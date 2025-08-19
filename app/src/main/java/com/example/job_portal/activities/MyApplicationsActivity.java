package com.example.job_portal.activities;


import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.job_portal.R;
import com.example.job_portal.adapter.MyApplicationsAdapter;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.JobApplication;
import com.example.job_portal.utils.SessionManager;

import java.util.ArrayList;

public class MyApplicationsActivity extends AppCompatActivity {
    ListView listView;
    SQLiteHelper db;
    ArrayList<JobApplication> appList;
    MyApplicationsAdapter adapter;
    String email;
    EditText etTitle, etKeyword;
    Spinner spinnerStatus;
    Button btnApplyFilter, btnClearFilter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_applications);

        // Initialize views
        etKeyword = findViewById(R.id.etKeyword);
        etTitle = findViewById(R.id.etTitle);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnApplyFilter = findViewById(R.id.btnApplyFilter);
        btnClearFilter = findViewById(R.id.btnClearFilter);
        listView = findViewById(R.id.listViewMyApplications);

        // Spinner setup
        ArrayAdapter<CharSequence> adapterSpinner = ArrayAdapter.createFromResource(
                this, R.array.status_options, android.R.layout.simple_spinner_item);
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapterSpinner);

        db = new SQLiteHelper(this);
        email = new SessionManager(this).getUserEmail();

        if (email == null || email.isEmpty()) {
            Toast.makeText(this, "Session expired! Please log in again.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Initial load without filters
        loadData(null, null, null);

        // Filter button logic
        btnApplyFilter.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String keyword = etKeyword.getText().toString().trim();
            String status = spinnerStatus.getSelectedItem().toString();
            if (status.equalsIgnoreCase("Search by status")) {
                status = null;
            }
            loadData(title, keyword, status);
        });

        // Clear filter button logic
        btnClearFilter.setOnClickListener(v -> {
            etTitle.setText("");
            etKeyword.setText("");
            spinnerStatus.setSelection(0);
            loadData(null, null, null);
        });
    }

    private void loadData(String title, String keyword, String status) {
        Cursor cursor = db.getApplicationsFiltered(email, title, keyword, status);
        appList = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                JobApplication job = new JobApplication();
                job.jobId = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                job.title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                job.description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                job.company = cursor.getString(cursor.getColumnIndexOrThrow("company"));
                job.location = cursor.getString(cursor.getColumnIndexOrThrow("location"));
                job.category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                job.education = cursor.getString(cursor.getColumnIndexOrThrow("education"));
                job.salary = cursor.getString(cursor.getColumnIndexOrThrow("salary"));
                job.skills = cursor.getString(cursor.getColumnIndexOrThrow("skills"));
                job.experience = cursor.getString(cursor.getColumnIndexOrThrow("experience"));
                job.deadline = cursor.getString(cursor.getColumnIndexOrThrow("deadline"));
                job.status = cursor.getString(cursor.getColumnIndexOrThrow("application_status"));
                job.coverLetter = cursor.getString(cursor.getColumnIndexOrThrow("coverLetter"));

                // Additional details
                job.objective = cursor.getString(cursor.getColumnIndexOrThrow("objective"));
                job.name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                job.motherName = cursor.getString(cursor.getColumnIndexOrThrow("motherName"));
                job.fatherName = cursor.getString(cursor.getColumnIndexOrThrow("fatherName"));
                job.phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
                job.presentAddress = cursor.getString(cursor.getColumnIndexOrThrow("presentAddress"));
                job.permanentAddress = cursor.getString(cursor.getColumnIndexOrThrow("permanentAddress"));
                job.educationBackground = cursor.getString(cursor.getColumnIndexOrThrow("education"));
                job.skill = cursor.getString(cursor.getColumnIndexOrThrow("skill"));
                job.workExperience = cursor.getString(cursor.getColumnIndexOrThrow("experience"));
                job.currentPosition = cursor.getString(cursor.getColumnIndexOrThrow("currentPosition"));
                job.projectUrl = cursor.getString(cursor.getColumnIndexOrThrow("projectUrl"));

                appList.add(job);
            } while (cursor.moveToNext());
        }

        if (appList.isEmpty()) {
            Toast.makeText(this, "❌ No applications found", Toast.LENGTH_SHORT).show();
        }

        adapter = new MyApplicationsAdapter(this, appList);
        listView.setAdapter(adapter);
    }
}



