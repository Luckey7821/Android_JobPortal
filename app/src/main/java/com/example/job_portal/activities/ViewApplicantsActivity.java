package com.example.job_portal.activities;

import android.widget.ArrayAdapter;
import android.widget.Spinner;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.example.job_portal.R;
import com.example.job_portal.adapter.ViewApplicantsAdapter;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.Applicant;
import com.example.job_portal.utils.SessionManager;

import android.database.Cursor;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import java.io.File;
import java.util.ArrayList;

public class ViewApplicantsActivity extends AppCompatActivity {

    ListView lvApplicants;
    int jobId;
    SQLiteHelper db;
    ViewApplicantsAdapter adapter;
    ArrayList<Applicant> applicantList;

    Spinner spinnerStatus;
    EditText etKeyword;
    Button btnApplyFilter, btnClearFilter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_applicants);

        spinnerStatus = findViewById(R.id.spinnerStatus);
        etKeyword = findViewById(R.id.etKeyword);
        btnApplyFilter = findViewById(R.id.btnApplyFilter);
        btnClearFilter = findViewById(R.id.btnClearFilter);
        EditText etAddress = findViewById(R.id.etAddress);
        EditText etSkill = findViewById(R.id.etSkill);
        EditText etExperience = findViewById(R.id.etExperience);
        EditText etKeyword = findViewById(R.id.etKeyword);
        Button btnApplyFilter = findViewById(R.id.btnApplyFilter);
        Button btnClearFilter = findViewById(R.id.btnClearFilter);

        // ✅ Setup custom adapter for spinner with custom layout
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.status_options,
                R.layout.spinner_item // 👉 custom XML file for styling the spinner text (you must create it)
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);



         new SessionManager(this).getUserEmail();
        lvApplicants = findViewById(R.id.lvApplicants);
        db = new SQLiteHelper(this);


        // Get recruiter email from session
        String recruiterEmail = new SessionManager(this).getUserEmail();

        if (recruiterEmail == null || recruiterEmail.isEmpty()) {
            Toast.makeText(this, "Invalid recruiter email", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnApplyFilter.setOnClickListener(v -> {
            String status = spinnerStatus.getSelectedItem().toString();
            if (status.equals("All")) status = null;

            String address = etAddress.getText().toString().trim();
            if (address.isEmpty()) address = null;

            String skill = etSkill.getText().toString().trim();
            if (skill.isEmpty()) skill = null;

            String experience = etExperience.getText().toString().trim();
            if (experience.isEmpty()) experience = null;

            String keyword = etKeyword.getText().toString().trim();
            if (keyword.isEmpty()) keyword = null;

            loadApplicants(recruiterEmail, status, address, skill, experience, keyword);
        });

        btnClearFilter.setOnClickListener(v -> {
            spinnerStatus.setSelection(0);
            etAddress.setText("");
            etSkill.setText("");
            etExperience.setText("");
            etKeyword.setText("");
            loadApplicants(recruiterEmail, null, null, null, null, null);
        });

        loadApplicants(recruiterEmail, null, null, null, null, null); // 👍 pass email
    }







private void loadApplicants(String recruiterEmail, String statusFilter, String addressFilter, String skillFilter, String experienceFilter, String keyword ) {
        applicantList = new ArrayList<>();
        //Cursor cursor = db.getApplicantsByRecruiterEmail(recruiterEmail );
    Cursor cursor = db.getApplicantsByFilters(recruiterEmail, statusFilter, addressFilter, skillFilter, experienceFilter, keyword);
        if (cursor.moveToFirst()) {
            do {
                String email = cursor.getString(cursor.getColumnIndexOrThrow("jobseekerEmail"));
                String status = cursor.getString(cursor.getColumnIndexOrThrow("application_status"));
                String coverLetter = cursor.getString(cursor.getColumnIndexOrThrow("coverLetter"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String motherName = cursor.getString(cursor.getColumnIndexOrThrow("motherName"));
                String fatherName = cursor.getString(cursor.getColumnIndexOrThrow("fatherName"));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
                String presentAddress = cursor.getString(cursor.getColumnIndexOrThrow("presentAddress"));
                String permanentAddress = cursor.getString(cursor.getColumnIndexOrThrow("permanentAddress"));
                String educationBackground = cursor.getString(cursor.getColumnIndexOrThrow("education"));
                String skill = cursor.getString(cursor.getColumnIndexOrThrow("skill"));
                String workExperience = cursor.getString(cursor.getColumnIndexOrThrow("experience"));
                String currentPosition = cursor.getString(cursor.getColumnIndexOrThrow("currentPosition"));
                String projectUrl = cursor.getString(cursor.getColumnIndexOrThrow("projectUrl"));


                applicantList.add(new Applicant(email, status, coverLetter, name, motherName, fatherName,
                        phone, presentAddress, permanentAddress,
                        educationBackground, skill, workExperience,
                        currentPosition, projectUrl));
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter = new ViewApplicantsAdapter(this, applicantList, db); // ✅ no jobId
        lvApplicants.setAdapter(adapter);
    }

}

