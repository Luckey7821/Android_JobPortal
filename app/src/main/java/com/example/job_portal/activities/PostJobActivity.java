package com.example.job_portal.activities;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;
import android.app.DatePickerDialog;

import java.util.Calendar;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import android.database.Cursor;

import java.util.HashMap;
import java.util.ArrayList;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;

public class PostJobActivity extends AppCompatActivity {

    EditText etTitle, etDescription, etCompany, etLocation;
    EditText etCategory, etEducation, etSalary, etSkills, etExperience, etDeadline;
    Button btnPostJob ;
    SQLiteHelper dbHelper;
    String recruiterEmail;

    //new
    ListView lvPostedJobs;

    ArrayList<HashMap<String, String>> jobList = new ArrayList<>();
    SimpleAdapter adapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_post_job);


        SharedPreferences sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE);
        String email = sharedPreferences.getString("email", null);
        String role = sharedPreferences.getString("role", null);



        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etCompany = findViewById(R.id.etCompany);
        etLocation = findViewById(R.id.etLocation);
        btnPostJob = findViewById(R.id.btnPostJob);
        etCategory = findViewById(R.id.etCategory);
        etEducation = findViewById(R.id.etEducation);
        etSalary = findViewById(R.id.etSalary);
        etSkills = findViewById(R.id.etSkills);
        etExperience = findViewById(R.id.etExperience);


        etDeadline = findViewById(R.id.etDeadline);

        //new
        btnPostJob = findViewById(R.id.btnPostJob);
        lvPostedJobs = findViewById(R.id.lvPostedJobs);

        // DatePickerDialog listener for deadline field
        etDeadline.setOnClickListener(v -> {
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(PostJobActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String formattedDate = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
                        etDeadline.setText(formattedDate);
                    }, year, month, day);
            datePickerDialog.show();
        });



        dbHelper = new SQLiteHelper(this);

        SharedPreferences sp = getSharedPreferences("login_session", MODE_PRIVATE);
        recruiterEmail = sp.getString("email", "");

        btnPostJob.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String desc = etDescription.getText().toString().trim();
            String company = etCompany.getText().toString().trim();
            String location = etLocation.getText().toString().trim();
            String category = etCategory.getText().toString().trim();
            String education = etEducation.getText().toString().trim();
            String salary = etSalary.getText().toString().trim();
            String skills = etSkills.getText().toString().trim();
            String experience = etExperience.getText().toString().trim();
            String deadline = etDeadline.getText().toString().trim();

            if (title.isEmpty() || desc.isEmpty() || company.isEmpty() || location.isEmpty() ||
            category.isEmpty() || education.isEmpty() || salary.isEmpty() || skills.isEmpty() ||
                    experience.isEmpty() || deadline.isEmpty()){
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }


            boolean inserted = dbHelper.insertJob(title, desc, company, location, recruiterEmail,   category, education, salary, skills, experience, deadline);

            if (inserted) {
                Toast.makeText(this, "Job posted successfully!", Toast.LENGTH_SHORT).show();
                // Clear form fields
                etTitle.setText("");
                etDescription.setText("");
                etCompany.setText("");
                etLocation.setText("");
                etCategory.setText("");
                etEducation.setText("");
                etSalary.setText("");
                etSkills.setText("");
                etExperience.setText("");
                etDeadline.setText("");

                finish(); // Close activity after posting
            } else {
                Toast.makeText(this, "Failed to post job", Toast.LENGTH_SHORT).show();
            }
        });
        loadPostedJobs();
    }

    private void clearFields() {
        etTitle.setText("");
        etDescription.setText("");
        etCompany.setText("");
        etLocation.setText("");
        etCategory.setText("");
        etEducation.setText("");
        etSalary.setText("");
        etSkills.setText("");
        etExperience.setText("");
        etDeadline.setText("");
    }

    private void loadPostedJobs() {
        jobList.clear();

        Cursor cursor = dbHelper.getJobsPostedBy(recruiterEmail);

        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> job = new HashMap<>();
                job.put("title", cursor.getString(cursor.getColumnIndexOrThrow("title")));
                job.put("company", cursor.getString(cursor.getColumnIndexOrThrow("company")));
                job.put("location", cursor.getString(cursor.getColumnIndexOrThrow("location")));
                job.put("deadline", cursor.getString(cursor.getColumnIndexOrThrow("deadline")));
                jobList.add(job);
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter = new SimpleAdapter(
                this,
                jobList,
                android.R.layout.simple_list_item_2,
                new String[]{"title", "company"},
                new int[]{android.R.id.text1, android.R.id.text2}
        );
        lvPostedJobs.setAdapter(adapter);
    }
}