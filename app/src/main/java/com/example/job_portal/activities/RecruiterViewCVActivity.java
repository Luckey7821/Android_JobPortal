package com.example.job_portal.activities;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.utils.SessionManager;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.job_portal.R;

public class RecruiterViewCVActivity extends AppCompatActivity {


    ImageView ivProfile;
    TextView tvName, tvEmail, tvFather, tvMother, tvPhone, tvPresent, tvPermanent,
            tvIntro, tvSkills, tvEducation, tvExperience, tvProject, tvNID,
            tvGender, tvReligion, tvNationality, tvRatingSummary;
    RatingBar ratingBar;
    Button btnRate;

    SQLiteHelper db;
    String jobseekerEmail, recruiterEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_recruiter_view_cvactivity);
        db = new SQLiteHelper(this);
        SessionManager session = new SessionManager(this);
        recruiterEmail = session.getUserEmail();

        // Get jobseeker email from intent
        jobseekerEmail = getIntent().getStringExtra("jobseeker_email");

        // ✅ Check if jobseeker email is null
        if (jobseekerEmail == null || jobseekerEmail.isEmpty()) {
            Toast.makeText(this, "No jobseeker email passed!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        // Bind views
        ivProfile = findViewById(R.id.ivProfile);
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvFather = findViewById(R.id.tvFather);
        tvMother = findViewById(R.id.tvMother);
        tvPhone = findViewById(R.id.tvPhone);
        tvPresent = findViewById(R.id.tvPresent);
        tvPermanent = findViewById(R.id.tvPermanent);
        tvIntro = findViewById(R.id.tvIntro);
        tvSkills = findViewById(R.id.tvSkills);
        tvEducation = findViewById(R.id.tvEducation);
        tvExperience = findViewById(R.id.tvExperience);
        tvProject = findViewById(R.id.tvProject);
        tvNID = findViewById(R.id.tvNID);
        tvGender = findViewById(R.id.tvGender);
        tvReligion = findViewById(R.id.tvReligion);
        tvNationality = findViewById(R.id.tvNationality);
        tvRatingSummary = findViewById(R.id.tvRatingSummary);
        ratingBar = findViewById(R.id.ratingBar);
        btnRate = findViewById(R.id.btnRate);

        loadCV();
        loadRatings();

        btnRate.setOnClickListener(v -> {
            if (db.hasRecruiterRated(jobseekerEmail, recruiterEmail)) {
                Toast.makeText(this, "You have already rated this CV", Toast.LENGTH_SHORT).show();
                return;
            }

            int rating = (int) ratingBar.getRating();
            if (rating == 0) {
                Toast.makeText(this, "Please select a rating", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = db.insertRating(jobseekerEmail, recruiterEmail, rating);
            if (success) {
                Toast.makeText(this, "Thank you for rating!", Toast.LENGTH_SHORT).show();
                loadRatings();
                btnRate.setEnabled(false);
                ratingBar.setIsIndicator(true);
            } else {
                Toast.makeText(this, "Rating failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCV() {
        Cursor cursor = db.getCVByEmail(jobseekerEmail);
        if (cursor.moveToFirst()) {
            tvName.setText("Name: " +cursor.getString(cursor.getColumnIndexOrThrow("name")));
            tvEmail.setText("Email: " +cursor.getString(cursor.getColumnIndexOrThrow("email")));
            tvFather.setText("Father's Name: " +cursor.getString(cursor.getColumnIndexOrThrow("fathername")));
            tvMother.setText("Mother's Name: " +cursor.getString(cursor.getColumnIndexOrThrow("mothername")));
            tvPhone.setText("Phone: " +cursor.getString(cursor.getColumnIndexOrThrow("phone")));
            tvPresent.setText("Present Address: " +cursor.getString(cursor.getColumnIndexOrThrow("presentaddress")));
            tvPermanent.setText("Permanent Address: " +cursor.getString(cursor.getColumnIndexOrThrow("permanentaddress")));
            tvIntro.setText("Introduction: " +cursor.getString(cursor.getColumnIndexOrThrow("shortintro")));
            tvSkills.setText("Skills: " +cursor.getString(cursor.getColumnIndexOrThrow("skill")));
            tvEducation.setText("Education: " +cursor.getString(cursor.getColumnIndexOrThrow("education")));
            tvExperience.setText("Experience: " +cursor.getString(cursor.getColumnIndexOrThrow("experience")));
            tvProject.setText("Project URL: " +cursor.getString(cursor.getColumnIndexOrThrow("projecturl")));
            tvNID.setText("NID: " +cursor.getString(cursor.getColumnIndexOrThrow("nid")));
            tvGender.setText("Gender: " +cursor.getString(cursor.getColumnIndexOrThrow("gender")));
            tvReligion.setText("Religion: " +cursor.getString(cursor.getColumnIndexOrThrow("religion")));
            tvNationality.setText("Nationality: " +cursor.getString(cursor.getColumnIndexOrThrow("nationality")));

            byte[] img = cursor.getBlob(cursor.getColumnIndexOrThrow("image"));
            if (img != null && img.length > 0) {
                Bitmap bmp = BitmapFactory.decodeByteArray(img, 0, img.length);
                ivProfile.setImageBitmap(bmp);
            }
        }
        cursor.close();
    }

    private void loadRatings() {
        float avg = db.getAverageRating(jobseekerEmail);
        int total = db.getTotalRatings(jobseekerEmail);
        tvRatingSummary.setText("Average Rating: " + avg + " (" + total + " votes)");

        if (db.hasRecruiterRated(jobseekerEmail, recruiterEmail)) {
            btnRate.setEnabled(false);
            ratingBar.setIsIndicator(true);
        }
    }
}