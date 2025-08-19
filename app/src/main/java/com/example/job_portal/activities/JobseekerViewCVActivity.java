package com.example.job_portal.activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.job_portal.R;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.utils.SessionManager;

import java.io.File;
import java.io.FileOutputStream;

public class JobseekerViewCVActivity extends AppCompatActivity {


    ImageView ivProfile;
    TextView tvName, tvFather, tvMother, tvPhone, tvPresent, tvPermanent, tvIntro, tvSkills,
            tvEducation, tvExperience, tvProjectUrl, tvNID, tvGender, tvReligion, tvNationality, tvRating;
    Button btnDownload;
    LinearLayout cvLayout;

    SQLiteHelper db;
    String jobseekerEmail;
    Bitmap profileBitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_jobseeker_view_cvactivity);
        db = new SQLiteHelper(this);
        SessionManager session = new SessionManager(this);
        jobseekerEmail = session.getUserEmail();

        // Initialize views
        ivProfile = findViewById(R.id.ivProfileView);
        tvName = findViewById(R.id.tvName);
        tvFather = findViewById(R.id.tvFather);
        tvMother = findViewById(R.id.tvMother);
        tvPhone = findViewById(R.id.tvPhone);
        tvPresent = findViewById(R.id.tvPresent);
        tvPermanent = findViewById(R.id.tvPermanent);
        tvIntro = findViewById(R.id.tvIntro);
        tvSkills = findViewById(R.id.tvSkills);
        tvEducation = findViewById(R.id.tvEducation);
        tvExperience = findViewById(R.id.tvExperience);
        tvProjectUrl = findViewById(R.id.tvProjectUrl);
        tvNID = findViewById(R.id.tvNID);
        tvGender = findViewById(R.id.tvGender);
        tvReligion = findViewById(R.id.tvReligion);
        tvNationality = findViewById(R.id.tvNationality);
        tvRating = findViewById(R.id.tvRatingView);
        btnDownload = findViewById(R.id.btnDownload);
        cvLayout = findViewById(R.id.cvLayout);

        loadCVData();

        btnDownload.setOnClickListener(v -> downloadCVAsImage());
    }

    void loadCVData() {
        Cursor cursor = db.getCVByEmail(jobseekerEmail);
        if (cursor.moveToFirst()) {
            tvName.setText("Name: " + cursor.getString(cursor.getColumnIndexOrThrow("name")));
            tvFather.setText("Father's Name: " + cursor.getString(cursor.getColumnIndexOrThrow("fathername")));
            tvMother.setText("Mother's Name: " + cursor.getString(cursor.getColumnIndexOrThrow("mothername")));
            tvPhone.setText("Phone: " + cursor.getString(cursor.getColumnIndexOrThrow("phone")));
            tvPresent.setText("Present Address: " + cursor.getString(cursor.getColumnIndexOrThrow("presentaddress")));
            tvPermanent.setText("Permanent Address: " + cursor.getString(cursor.getColumnIndexOrThrow("permanentaddress")));
            tvIntro.setText("Intro: " + cursor.getString(cursor.getColumnIndexOrThrow("shortintro")));
            tvSkills.setText("Skills: " + cursor.getString(cursor.getColumnIndexOrThrow("skill")));
            tvEducation.setText("Education: " + cursor.getString(cursor.getColumnIndexOrThrow("education")));
            tvExperience.setText("Experience: " + cursor.getString(cursor.getColumnIndexOrThrow("experience")));
            tvProjectUrl.setText("Project URL: " + cursor.getString(cursor.getColumnIndexOrThrow("projecturl")));
            tvNID.setText("NID: " + cursor.getString(cursor.getColumnIndexOrThrow("nid")));
            tvGender.setText("Gender: " + cursor.getString(cursor.getColumnIndexOrThrow("gender")));
            tvReligion.setText("Religion: " + cursor.getString(cursor.getColumnIndexOrThrow("religion")));
            tvNationality.setText("Nationality: " + cursor.getString(cursor.getColumnIndexOrThrow("nationality")));

            byte[] img = cursor.getBlob(cursor.getColumnIndexOrThrow("image"));
            if (img != null) {
                profileBitmap = BitmapFactory.decodeByteArray(img, 0, img.length);
                ivProfile.setImageBitmap(profileBitmap);
            }

            float avg = db.getAverageRating(jobseekerEmail);
            int total = db.getTotalRatings(jobseekerEmail);
            tvRating.setText("Rating: " + avg + " (" + total + " votes)");
        }
    }

    void downloadCVAsImage() {
        cvLayout.setDrawingCacheEnabled(true);
        Bitmap bitmap = Bitmap.createBitmap(cvLayout.getDrawingCache());
        cvLayout.setDrawingCacheEnabled(false);

        try {
            File file = new File(Environment.getExternalStorageDirectory(), "JobSeeker_CV_" + System.currentTimeMillis() + ".png");
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.flush();
            out.close();
            Toast.makeText(this, "CV downloaded successfully:\n" + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Download failed!", Toast.LENGTH_SHORT).show();
        }
    }
}