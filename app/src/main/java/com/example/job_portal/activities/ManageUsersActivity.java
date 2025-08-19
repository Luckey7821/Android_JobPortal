package com.example.job_portal.activities;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.job_portal.R;
import com.example.job_portal.adapter.ManageUsersAdapter;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.User;

import java.text.SimpleDateFormat;
import java.util.*;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Toast;



import java.util.ArrayList;
import java.util.List;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;

public class ManageUsersActivity extends AppCompatActivity  {

    Spinner roleSpinner;
    EditText etSearch;
    Button btnSearch;
    RecyclerView recyclerUsers;
    TextView tvTotalUsers, tvActiveUsers, tvRecruiters, tvSeekers, tvRecent7Days, tvRecent1Month;

    SQLiteHelper db;
    ManageUsersAdapter adapter;
    ArrayList<User> userList = new ArrayList<>();
    String[] roles = {"All", "Admin", "Recruiter", "Job Seeker"};


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_manage_users);

        // Initialize views
        roleSpinner = findViewById(R.id.spinnerRole);
        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        recyclerUsers = findViewById(R.id.recyclerUsers);
        tvTotalUsers = findViewById(R.id.tvTotalUsers);
        tvActiveUsers = findViewById(R.id.tvActiveUsers);
        tvRecruiters = findViewById(R.id.tvRecruiters);
        tvSeekers = findViewById(R.id.tvSeekers);
        tvRecent7Days = findViewById(R.id.tvRecent7Days);
        tvRecent1Month = findViewById(R.id.tvRecent1Month);

        db = new SQLiteHelper(this);

        // Spinner setup
        ArrayAdapter<String> adapterRoles = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roles);
        roleSpinner.setAdapter(adapterRoles);

        // Recycler setup
        recyclerUsers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ManageUsersAdapter(this, userList, db);
        recyclerUsers.setAdapter(adapter);

        loadSummaryCounts();
        loadUsers(null, null);

        btnSearch.setOnClickListener(v -> {
            String role = roleSpinner.getSelectedItem().toString();
            String keyword = etSearch.getText().toString().trim();
            loadUsers(role, keyword);
        });
    }

    private void loadSummaryCounts() {
        tvTotalUsers.setText("Total Users: " + db.countUsers(null));
        tvActiveUsers.setText("Active Users: " + db.getActiveUserCount());
        tvRecruiters.setText("Recruiters: " + db.countUsers("Recruiter"));
        tvSeekers.setText("Job Seekers: " + db.countUsers("Job Seeker"));

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar cal = Calendar.getInstance();

        cal.add(Calendar.DAY_OF_YEAR, -7);
        String since7Days = sdf.format(cal.getTime());
        Cursor cursor7 = db.getNewUsers(since7Days);
        tvRecent7Days.setText("Last 7 Days: " + cursor7.getCount());
        cursor7.close();

        cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -30);
        String since30Days = sdf.format(cal.getTime());
        Cursor cursor30 = db.getNewUsers(since30Days);
        tvRecent1Month.setText("Last 1 Month: " + cursor30.getCount());
        cursor30.close();
    }

    private void loadUsers(String role, String keyword) {
        userList.clear();
        Cursor cursor = db.getUsersByFilter(
                (role != null && !role.equals("All")) ? role : null,
                keyword,
                100, 0
        );

        if (cursor.moveToFirst()) {
            do {
                User u = new User(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("name")),
                        cursor.getString(cursor.getColumnIndexOrThrow("email")),
                        "", // password is not needed here
                        cursor.getString(cursor.getColumnIndexOrThrow("role")),
                        cursor.getString(cursor.getColumnIndexOrThrow("status")),
                        cursor.getString(cursor.getColumnIndexOrThrow("registration_date"))
                );
                userList.add(u);

            } while (cursor.moveToNext());
        }

        cursor.close();
        adapter.notifyDataSetChanged();
    }
}