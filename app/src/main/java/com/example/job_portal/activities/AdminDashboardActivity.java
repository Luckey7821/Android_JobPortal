package com.example.job_portal.activities;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.job_portal.R;
import android.os.Bundle;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.job_portal.R;


import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

import com.example.job_portal.database.SQLiteHelper;



public class AdminDashboardActivity extends AppCompatActivity {
    private TextView tvRealTimeClock, tvRealTimeDate;
    private Handler handler = new Handler();
    private Button btnManageCompanies;


    private Button btnManageUsers, btnManageJobs, btnSystemSettings, btnLogout;
    // Report TableLayouts
    private TableLayout tableUserReport;
    private TableLayout tableJobCategory;
    private TableLayout tableApplicationStatus;

    private SQLiteHelper dbHelper;
    private Runnable timeRunnable = new Runnable() {
        @Override
        public void run() {
            updateDateTime();
            handler.postDelayed(this, 1000); // update every 1 second
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);
        tvRealTimeClock = findViewById(R.id.tvRealTimeClock);
        tvRealTimeDate = findViewById(R.id.tvRealTimeDate);

        btnManageUsers = findViewById(R.id.btnManageUsers);
        btnManageJobs = findViewById(R.id.btnManageJobs);
        btnSystemSettings = findViewById(R.id.btnSystemSettings);
        btnLogout = findViewById(R.id.btnLogout);

        // Report tables
        tableUserReport = findViewById(R.id.tableUserReport);
        tableJobCategory = findViewById(R.id.tableJobCategory);
        tableApplicationStatus = findViewById(R.id.tableApplicationStatus);
        // DB Helper init
        dbHelper = new SQLiteHelper(this);

        btnManageCompanies = findViewById(R.id.btnManageCompanies);
        btnManageCompanies.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, CompanyManagementActivity.class);
            startActivity(intent);
        });



        btnManageUsers.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, ManageUsersActivity.class);
            startActivity(intent);
        });

        btnManageJobs.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, ManageJobsActivity.class);
            startActivity(intent);
        });

        btnSystemSettings.setOnClickListener(v -> {
            Toast.makeText(this, "System Settings clicked", Toast.LENGTH_SHORT).show();
            // TODO: Add SystemSettingsActivity intent later
        });

        btnLogout.setOnClickListener(v -> logout());

        // Start clock update
        handler.post(timeRunnable);

        // Load reports
        loadMonthlyUserRegistrationsReport();
        loadJobPostCategoryReport();
        loadApplicationStatusSummaryReport();
    }

    private void updateDateTime() {
        String currentTime = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        tvRealTimeClock.setText(currentTime);
        tvRealTimeDate.setText(currentDate);
    }

    private void logout() {
        // TODO: Add your logout logic here (clear session, preferences, etc)
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(AdminDashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // clear back stack
        startActivity(intent);
        finish();
    }

    // --- Report loaders below ---

    private void loadMonthlyUserRegistrationsReport() {
        // Clear previous rows except header if any
        tableUserReport.removeAllViews();

        // Add header row
        TableRow header = new TableRow(this);
        header.setBackgroundColor(0xFFE0E0E0); // light gray bg

        TextView monthHeader = createTableCell("Month", true);
        TextView countHeader = createTableCell("Registrations", true);
        header.addView(monthHeader);
        header.addView(countHeader);

        tableUserReport.addView(header);

        // Fetch data from DB helper
        Map<String, Integer> data = dbHelper.getMonthlyUserRegistrations();  // You must implement this method

        if (data != null && !data.isEmpty()) {
            for (Map.Entry<String, Integer> entry : data.entrySet()) {
                TableRow row = new TableRow(this);
                row.addView(createTableCell(entry.getKey(), false));
                row.addView(createTableCell(String.valueOf(entry.getValue()), false));
                tableUserReport.addView(row);
            }
        } else {
            TableRow row = new TableRow(this);
            TextView emptyText = createTableCell("No data available", false);
            emptyText.setGravity(Gravity.CENTER);
            row.addView(emptyText);
            tableUserReport.addView(row);
        }
    }

    private void loadJobPostCategoryReport() {
        tableJobCategory.removeAllViews();

        TableRow header = new TableRow(this);
        header.setBackgroundColor(0xFFE0E0E0);

        header.addView(createTableCell("Category", true));
        header.addView(createTableCell("Posts", true));
        tableJobCategory.addView(header);

        Map<String, Integer> data = dbHelper.getJobPostCountByCategory(); // Implement this method

        if (data != null && !data.isEmpty()) {
            for (Map.Entry<String, Integer> entry : data.entrySet()) {
                TableRow row = new TableRow(this);
                row.addView(createTableCell(entry.getKey(), false));
                row.addView(createTableCell(String.valueOf(entry.getValue()), false));
                tableJobCategory.addView(row);
            }
        } else {
            TableRow row = new TableRow(this);
            TextView emptyText = createTableCell("No data available", false);
            emptyText.setGravity(Gravity.CENTER);
            row.addView(emptyText);
            tableJobCategory.addView(row);
        }
    }

    private void loadApplicationStatusSummaryReport() {
        tableApplicationStatus.removeAllViews();

        TableRow header = new TableRow(this);
        header.setBackgroundColor(0xFFE0E0E0);

        header.addView(createTableCell("Status", true));
        header.addView(createTableCell("Count", true));
        tableApplicationStatus.addView(header);

        Map<String, Integer> data = dbHelper.getApplicationStatusSummary(); // Implement this method

        if (data != null && !data.isEmpty()) {
            for (Map.Entry<String, Integer> entry : data.entrySet()) {
                TableRow row = new TableRow(this);
                row.addView(createTableCell(entry.getKey(), false));
                row.addView(createTableCell(String.valueOf(entry.getValue()), false));
                tableApplicationStatus.addView(row);
            }
        } else {
            TableRow row = new TableRow(this);
            TextView emptyText = createTableCell("No data available", false);
            emptyText.setGravity(Gravity.CENTER);
            row.addView(emptyText);
            tableApplicationStatus.addView(row);
        }
    }
    // Helper method to create TextView for table cell
    private TextView createTableCell(String text, boolean isHeader) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setPadding(24, 16, 24, 16);
        tv.setGravity(Gravity.CENTER);

        if (isHeader) {
            tv.setTextSize(18);
            tv.setTypeface(null, android.graphics.Typeface.BOLD);
        } else {
            tv.setTextSize(16);
        }
        return tv;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(timeRunnable);
    }
}