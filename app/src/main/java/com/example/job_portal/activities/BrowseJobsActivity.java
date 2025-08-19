package com.example.job_portal.activities;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.ArrayAdapter;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.JobPost;

import java.util.ArrayList;
import java.util.List;import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.job_portal.R;
import com.example.job_portal.adapter.JobPostAdapter;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.JobPost;
import com.example.job_portal.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;


public class BrowseJobsActivity extends AppCompatActivity {

    EditText etKeyword, etLocation, etCompany, etSkills, etCategory;
    Button btnClearFilters;
    RecyclerView rvJobs;
    SQLiteHelper dbHelper;

    List<JobPost> allJobs = new ArrayList<>();
    List<JobPost> displayedJobs = new ArrayList<>();
    JobPostAdapter adapter;
    String jobseekerEmail;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_browse_jobs);

//        SessionManager session = new SessionManager(this);
//        String email = session.getUserEmail();
//        String role = session.getUserRole();

        SharedPreferences sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE);
        String email = sharedPreferences.getString("email", null);
        String role = sharedPreferences.getString("role", null);


        etKeyword = findViewById(R.id.etKeyword);
        etLocation = findViewById(R.id.etLocation);
        etCompany = findViewById(R.id.etCompany);
        etSkills = findViewById(R.id.etSkills);
        etCategory = findViewById(R.id.etCategory);
        btnClearFilters = findViewById(R.id.btnClearFilters);
        rvJobs = findViewById(R.id.rvJobs);
        dbHelper = new SQLiteHelper(this);

        SharedPreferences sp = getSharedPreferences("login_session", MODE_PRIVATE);
        jobseekerEmail = sp.getString("email", "");

        loadAllJobs();
        setupRecyclerView();
        setupSearchFilters();

        btnClearFilters.setOnClickListener(v -> clearFilters());
    }

    private void loadAllJobs() {
        allJobs.clear();
        Cursor cursor = dbHelper.getAllJobs();
        if (cursor.moveToFirst()) {
            do {
                JobPost job = new JobPost(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getString(cursor.getColumnIndexOrThrow("company")),
                        cursor.getString(cursor.getColumnIndexOrThrow("location")),
                        cursor.getString(cursor.getColumnIndexOrThrow("category")),
                        cursor.getString(cursor.getColumnIndexOrThrow("education")),
                        cursor.getString(cursor.getColumnIndexOrThrow("salary")),
                        cursor.getString(cursor.getColumnIndexOrThrow("skills")),
                        cursor.getString(cursor.getColumnIndexOrThrow("experience")),
                        cursor.getString(cursor.getColumnIndexOrThrow("deadline")),
                        cursor.getString(cursor.getColumnIndexOrThrow("postedBy"))
                );
                allJobs.add(job);
            } while (cursor.moveToNext());
        }
        cursor.close();
    }


    private void setupRecyclerView() {
        rvJobs.setLayoutManager(new LinearLayoutManager(this));
        displayedJobs.clear();
        displayedJobs.addAll(allJobs);
        adapter = new JobPostAdapter(this, displayedJobs, jobseekerEmail);
        rvJobs.setAdapter(adapter);
    }

    private void setupSearchFilters() {
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                filterJobs();
            }
        };

        etKeyword.addTextChangedListener(watcher);
        etLocation.addTextChangedListener(watcher);
        etCompany.addTextChangedListener(watcher);
    }

    private void filterJobs() {
        String keyword = etKeyword.getText().toString().toLowerCase().trim();
        String location = etLocation.getText().toString().toLowerCase().trim();
        String company = etCompany.getText().toString().toLowerCase().trim();

        List<JobPost> filtered = new ArrayList<>();
        for (JobPost job : allJobs) {
            if ((keyword.isEmpty() || job.title.toLowerCase().contains(keyword) || job.description.toLowerCase().contains(keyword)) &&
                    (location.isEmpty() || job.location.toLowerCase().contains(location)) &&
                    (company.isEmpty() || job.company.toLowerCase().contains(company))) {
                filtered.add(job);
            }
        }

        displayedJobs.clear();
        displayedJobs.addAll(filtered);
        adapter = new JobPostAdapter(this, displayedJobs, jobseekerEmail);
        rvJobs.setAdapter(adapter);
    }

    private void clearFilters() {
        etKeyword.setText("");
        etLocation.setText("");
        etCompany.setText("");
        displayedJobs.clear();
        displayedJobs.addAll(allJobs);
        adapter = new JobPostAdapter(this, displayedJobs, jobseekerEmail);
        rvJobs.setAdapter(adapter);
    }
}




