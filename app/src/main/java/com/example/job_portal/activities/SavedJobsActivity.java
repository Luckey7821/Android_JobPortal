package com.example.job_portal.activities;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.job_portal.R;
import com.example.job_portal.adapter.SavedJobAdapter;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.JobPost;

import java.util.ArrayList;
import java.util.List;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.job_portal.R;
import com.example.job_portal.adapter.SavedJobAdapter;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.JobPost;

import java.util.ArrayList;
import java.util.List;

public class SavedJobsActivity extends AppCompatActivity {
    RecyclerView rvSavedJobs;
    TextView tvEmptyMessage;
    Button btnClearFilter;
    SQLiteHelper dbHelper;
    List<JobPost> savedJobs = new ArrayList<>();
    SavedJobAdapter adapter;
    String jobseekerEmail;
    String currentKeyword = null;
    String currentLocation = null;


    EditText etKeyword, etLocation;
    Button btnFilter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_saved_jobs);
        // UI references
        rvSavedJobs = findViewById(R.id.rvSavedJobs);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        btnClearFilter = findViewById(R.id.btnClearFilter);

        // New UI bind for filter inputs and button
        etKeyword = findViewById(R.id.etKeyword);
        etLocation = findViewById(R.id.etLocation);
        btnFilter = findViewById(R.id.btnFilter);
        dbHelper = new SQLiteHelper(this);

        // Get email from session
        SharedPreferences sp = getSharedPreferences("login_session", MODE_PRIVATE);
        jobseekerEmail = sp.getString("email", "");
        btnClearFilter.setOnClickListener(v -> {
            currentKeyword = null;
            currentLocation = null;
            loadSavedJobs(null, null);  // Clear filters, reload all
        });

        // Set RecyclerView layout & adapter with empty list initially
        rvSavedJobs.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SavedJobAdapter(this, savedJobs);
        rvSavedJobs.setAdapter(adapter);

       // loadSavedJobs();

        // Load all saved jobs initially
        loadSavedJobs(null, null);

        // Filter button listener
        btnFilter.setOnClickListener(v -> {
            String keyword = etKeyword.getText().toString().trim();
            String location = etLocation.getText().toString().trim();
            loadSavedJobs(keyword, location);
        });
    }

    private void loadSavedJobs(String keyword, String location) {
        currentKeyword = keyword;
        currentLocation = location;
        savedJobs.clear();

        Cursor cursor = dbHelper.getSavedJobs(jobseekerEmail);

        if (cursor.moveToFirst()) {
            do {
                JobPost job = new JobPost();
                job.id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                job.title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                job.description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                job.company = cursor.getString(cursor.getColumnIndexOrThrow("company"));
                job.location = cursor.getString(cursor.getColumnIndexOrThrow("location"));
                // ✅ Add these lines to load additional fields:
                job.category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                job.education = cursor.getString(cursor.getColumnIndexOrThrow("education"));
                job.salary = cursor.getString(cursor.getColumnIndexOrThrow("salary"));
                job.skills = cursor.getString(cursor.getColumnIndexOrThrow("skills"));
                job.experience = cursor.getString(cursor.getColumnIndexOrThrow("experience"));
                job.deadline = cursor.getString(cursor.getColumnIndexOrThrow("deadline"));
                // Filter logic:
                boolean matchesKeyword = true;
                boolean matchesLocation = true;

                if (keyword != null && !keyword.isEmpty()) {
                    String lowerKeyword = keyword.toLowerCase();
                    matchesKeyword = job.title.toLowerCase().contains(lowerKeyword) ||
                            job.description.toLowerCase().contains(lowerKeyword);
                }

                if (location != null && !location.isEmpty()) {
                    matchesLocation = job.location.toLowerCase().contains(location.toLowerCase());
                }

                if (matchesKeyword && matchesLocation) {
                    savedJobs.add(job);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();

        if (savedJobs.isEmpty()) {
            tvEmptyMessage.setVisibility(View.VISIBLE);
        } else {
            tvEmptyMessage.setVisibility(View.GONE);
        }

        adapter.notifyDataSetChanged();
    }



//    private void loadSavedJobs() {
//        savedJobs.clear();
//        Cursor cursor = dbHelper.getSavedJobs(jobseekerEmail);
//
//        if (cursor.moveToFirst()) {
//            do {
//                JobPost job = new JobPost();
//                job.id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
//                job.title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
//                job.description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
//                job.company = cursor.getString(cursor.getColumnIndexOrThrow("company"));
//                job.location = cursor.getString(cursor.getColumnIndexOrThrow("location"));
//                savedJobs.add(job);
//            } while (cursor.moveToNext());
//        }
//        cursor.close();
//
//        if (savedJobs.isEmpty()) {
//            tvEmptyMessage.setVisibility(View.VISIBLE);
//        } else {
//            tvEmptyMessage.setVisibility(View.GONE);
//        }
//
//        adapter = new SavedJobAdapter(this, savedJobs);
//        rvSavedJobs.setLayoutManager(new LinearLayoutManager(this));
//        rvSavedJobs.setAdapter(adapter);
//    }

    // Optional: Reload if coming back from details/remove
    @Override
    protected void onResume() {
        super.onResume();
        loadSavedJobs(currentKeyword, currentLocation);
    }
}