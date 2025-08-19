package com.example.job_portal.activities;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.job_portal.R;
import com.example.job_portal.adapter.RecentJobPostsAdapter;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.JobPost;

public class ManageJobsActivity extends AppCompatActivity {

    private SQLiteHelper dbHelper;

    private LinearLayout summaryCardsContainer, statusOverviewContainer;
    private RecyclerView rvRecentJobs;
    private RecentJobPostsAdapter recentJobPostsAdapter;
    private Button btnLast7Days, btnLast1Month;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_manage_jobs);
        dbHelper = new SQLiteHelper(this);

        summaryCardsContainer = findViewById(R.id.summary_cards_container);
        statusOverviewContainer = findViewById(R.id.status_overview_container);
        rvRecentJobs = findViewById(R.id.rvRecentJobs);
        btnLast7Days = findViewById(R.id.btnLast7Days);
        btnLast1Month = findViewById(R.id.btnLast1Month);

        // RecyclerView setup
        rvRecentJobs.setLayoutManager(new LinearLayoutManager(this));
        recentJobPostsAdapter = new RecentJobPostsAdapter();
        rvRecentJobs.setAdapter(recentJobPostsAdapter);

        loadSummaryCards();
        loadStatusOverview();

        // Load recent jobs - default last 7 days
        loadRecentJobs(7);

        btnLast7Days.setOnClickListener(v -> {
            loadRecentJobs(7);
        });

        btnLast1Month.setOnClickListener(v -> {
            loadRecentJobs(30);
        });
    }



    private void loadSummaryCards() {
        summaryCardsContainer.removeAllViews();

        // Total counts
        addSummaryCard("Total Job Posts", String.valueOf(dbHelper.getTotalJobPostCount()), "#4CAF50");
        addSummaryCard("Total Applications", String.valueOf(countTotalApplications()), "#2196F3");
        addSummaryCard("Last 7 Days Posted Jobs", String.valueOf(countJobsSince(getDateBeforeDays(7))), "#FF9800");
        addSummaryCard("Last 1 Month Posted Jobs", String.valueOf(countJobsSince(getDateBeforeDays(30))), "#9C27B0");
        addSummaryCard("Monthly Applications", String.valueOf(dbHelper.getMonthlyApplicationCount()), "#009688");

        // Category-wise job post counts
        try {
            Map<String, Integer> categoryCounts = dbHelper.getJobPostCountByCategory();
            if (categoryCounts != null && !categoryCounts.isEmpty()) {
                StringBuilder categories = new StringBuilder();
                for (Map.Entry<String, Integer> entry : categoryCounts.entrySet()) {
                    categories.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
                }
                addSummaryCard("Category-wise Jobs", categories.toString().trim(), "#607D8B");
            }
        } catch (Exception e) {
            addSummaryCard("Category-wise Jobs", "Error loading data", "#607D8B");
        }

        // Company-wise job post counts
        try {
            Map<String, Integer> companyCounts = dbHelper.getCompanyWiseJobCount(); // ✅ updated usage
            if (companyCounts != null && !companyCounts.isEmpty()) {
                StringBuilder companies = new StringBuilder();
                for (Map.Entry<String, Integer> entry : companyCounts.entrySet()) {
                    companies.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
                }
                addSummaryCard("Company-wise Jobs", companies.toString().trim(), "#E91E63");
            }
        } catch (Exception e) {
            addSummaryCard("Company-wise Jobs", "Error loading data", "#E91E63");
        }
    }

//    private void loadSummaryCards() {
//        summaryCardsContainer.removeAllViews();
//
//        addSummaryCard("Total Job Posts", String.valueOf(dbHelper.getTotalJobPostCount()), "#4CAF50");
//        addSummaryCard("Total Applications", String.valueOf(countTotalApplications()), "#2196F3");
//        addSummaryCard("Last 7 Days Posted Jobs", String.valueOf(countJobsSince(getDateBeforeDays(7))), "#FF9800");
//        addSummaryCard("Last 1 Month Posted Jobs", String.valueOf(countJobsSince(getDateBeforeDays(30))), "#9C27B0");
//        addSummaryCard("Monthly Applications", String.valueOf(dbHelper.getMonthlyApplicationCount()), "#009688");
//
//        // Category-wise job post counts
//        Map<String, Integer> categoryCounts = dbHelper.getJobPostCountByCategory();
//        StringBuilder categories = new StringBuilder();
//        for (Map.Entry<String, Integer> entry : categoryCounts.entrySet()) {
//            categories.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
//        }
//        addSummaryCard("Category-wise Jobs", categories.toString(), "#607D8B");
//
//
//        // Company-wise job counts
//        Map<String, Integer> companyCounts = getCompanyWiseJobCount();
//        StringBuilder companies = new StringBuilder();
//        for (Map.Entry<String, Integer> entry : companyCounts.entrySet()) {
//            companies.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
//        }
//        addSummaryCard("Company-wise Jobs", companies.toString(), "#E91E63");
//    }

    private void addSummaryCard(String title, String value, String bgColor) {
        TextView tv = new TextView(this);
        tv.setText(title + "\n" + value);
        tv.setTextColor(0xFFFFFFFF);
        tv.setBackgroundColor(android.graphics.Color.parseColor(bgColor));
        tv.setPadding(24, 32, 24, 32);
        tv.setTextSize(14f);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(12, 0, 12, 0);
        tv.setLayoutParams(params);
        tv.setMinWidth(260);
        summaryCardsContainer.addView(tv);
    }

    private Map<String, Integer> getCompanyWiseJobCount() {
        // Simple implementation: group by company name from job_posts table
        return dbHelper.getCompanyWiseJobCount();
    }

    private void loadStatusOverview() {
        statusOverviewContainer.removeAllViews();

        Map<String, Integer> statusMap = dbHelper.getApplicationStatusSummary();

        int[] colors = new int[]{
                0xFF4CAF50, // Accepted - Green
                0xFF2196F3, // Applied - Blue
                0xFFF44336, // Rejected - Red
                0xFFFFC107, // Shortlisted - Amber
                0xFF9E9E9E  // Pending - Grey
        };

        int i = 0;
        for (Map.Entry<String, Integer> entry : statusMap.entrySet()) {
            TextView tv = new TextView(this);
            tv.setText(entry.getKey() + ": " + entry.getValue());
            tv.setTextColor(0xFFFFFFFF);
            tv.setBackgroundColor(colors[i % colors.length]);
            tv.setPadding(20, 20, 20, 20);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            params.setMargins(8, 0, 8, 0);
            tv.setLayoutParams(params);
            tv.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            statusOverviewContainer.addView(tv);
            i++;
        }
    }

    private void loadRecentJobs(int daysAgo) {
        String sinceDate = getDateBeforeDays(daysAgo);
        List<JobPost> jobs = new ArrayList<>();

        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT * FROM job_posts WHERE deadline >= ? ORDER BY deadline DESC", new String[]{sinceDate});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                String company = cursor.getString(cursor.getColumnIndexOrThrow("company"));
                String location = cursor.getString(cursor.getColumnIndexOrThrow("location"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                String deadline = cursor.getString(cursor.getColumnIndexOrThrow("deadline"));
                jobs.add(new JobPost(id, title, "", company, location, category, "", "", "", "", deadline, ""));


            }
            cursor.close();
        }

        recentJobPostsAdapter.setJobList(jobs);
        Toast.makeText(this, jobs.size() + " jobs loaded.", Toast.LENGTH_SHORT).show();
    }

    private int countTotalApplications() {
        int count = 0;
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM applications", null);
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    private int countJobsSince(String sinceDate) {
        int count = 0;
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM job_posts WHERE deadline >= ?", new String[]{sinceDate});
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    private String getDateBeforeDays(int days) {
        long millis = System.currentTimeMillis() - (long)days * 24 * 60 * 60 * 1000;
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date(millis));
    }
}