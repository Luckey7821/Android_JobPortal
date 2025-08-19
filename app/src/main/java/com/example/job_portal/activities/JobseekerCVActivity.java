package com.example.job_portal.activities;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.utils.SessionManager;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.job_portal.R;

public class JobseekerCVActivity extends AppCompatActivity {


    EditText etName, etFather, etMother, etPhone, etPresent, etPermanent, etIntro, etSkills,
            etEducation, etExperience, etProjectUrl, etNID, etGender, etReligion, etNationality;

    ImageView ivProfile;
    Button btnSave;
    TextView tvRating;
    byte[] imageBytes;

    static final int PICK_IMAGE = 101;
    SQLiteHelper db;
    String jobseekerEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_jobseeker_cvactivity);
        db = new SQLiteHelper(this);
        SessionManager session = new SessionManager(this);
        jobseekerEmail = session.getUserEmail();

        // Initialize views
        etName = findViewById(R.id.etName);
        etFather = findViewById(R.id.etFather);
        etMother = findViewById(R.id.etMother);
        etPhone = findViewById(R.id.etPhone);
        etPresent = findViewById(R.id.etPresent);
        etPermanent = findViewById(R.id.etPermanent);
        etIntro = findViewById(R.id.etIntro);
        etSkills = findViewById(R.id.etSkills);
        etEducation = findViewById(R.id.etEducation);
        etExperience = findViewById(R.id.etExperience);
        etProjectUrl = findViewById(R.id.etProjectUrl);
        etNID = findViewById(R.id.etNID);
        etGender = findViewById(R.id.etGender);
        etReligion = findViewById(R.id.etReligion);
        etNationality = findViewById(R.id.etNationality);
        ivProfile = findViewById(R.id.ivProfile);
        btnSave = findViewById(R.id.btnSave);
        tvRating = findViewById(R.id.tvRating);

        loadCV();

        ivProfile.setOnClickListener(v -> chooseImage());
        btnSave.setOnClickListener(v -> saveCV());
    }

    void loadCV() {
        Cursor cursor = db.getCVByEmail(jobseekerEmail);
        if (cursor.moveToFirst()) {
            etName.setText(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            etFather.setText(cursor.getString(cursor.getColumnIndexOrThrow("fathername")));
            etMother.setText(cursor.getString(cursor.getColumnIndexOrThrow("mothername")));
            etPhone.setText(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
            etPresent.setText(cursor.getString(cursor.getColumnIndexOrThrow("presentaddress")));
            etPermanent.setText(cursor.getString(cursor.getColumnIndexOrThrow("permanentaddress")));
            etIntro.setText(cursor.getString(cursor.getColumnIndexOrThrow("shortintro")));
            etSkills.setText(cursor.getString(cursor.getColumnIndexOrThrow("skill")));
            etEducation.setText(cursor.getString(cursor.getColumnIndexOrThrow("education")));
            etExperience.setText(cursor.getString(cursor.getColumnIndexOrThrow("experience")));
            etProjectUrl.setText(cursor.getString(cursor.getColumnIndexOrThrow("projecturl")));
            etNID.setText(cursor.getString(cursor.getColumnIndexOrThrow("nid")));
            etGender.setText(cursor.getString(cursor.getColumnIndexOrThrow("gender")));
            etReligion.setText(cursor.getString(cursor.getColumnIndexOrThrow("religion")));
            etNationality.setText(cursor.getString(cursor.getColumnIndexOrThrow("nationality")));

            byte[] img = cursor.getBlob(cursor.getColumnIndexOrThrow("image"));
            if (img != null) {
                imageBytes = img;
                Bitmap bmp = BitmapFactory.decodeByteArray(img, 0, img.length);
                ivProfile.setImageBitmap(bmp);
            }
        }

        float avg = db.getAverageRating(jobseekerEmail);
        int total = db.getTotalRatings(jobseekerEmail);
        tvRating.setText("Rating: " + avg + " (" + total + " votes)");
    }

    void saveCV() {
        ContentValues values = new ContentValues();
        values.put("name", etName.getText().toString());
        values.put("email", jobseekerEmail);
        values.put("fathername", etFather.getText().toString());
        values.put("mothername", etMother.getText().toString());
        values.put("phone", etPhone.getText().toString());
        values.put("presentaddress", etPresent.getText().toString());
        values.put("permanentaddress", etPermanent.getText().toString());
        values.put("shortintro", etIntro.getText().toString());
        values.put("skill", etSkills.getText().toString());
        values.put("education", etEducation.getText().toString());
        values.put("experience", etExperience.getText().toString());
        values.put("projecturl", etProjectUrl.getText().toString());
        values.put("nid", etNID.getText().toString());
        values.put("gender", etGender.getText().toString());
        values.put("religion", etReligion.getText().toString());
        values.put("nationality", etNationality.getText().toString());
        values.put("image", imageBytes);

        boolean result = db.insertOrUpdateCV(values, jobseekerEmail);
        if (result) {
            Toast.makeText(this, "CV saved successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error saving CV.", Toast.LENGTH_SHORT).show();
        }
    }

    void chooseImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                ivProfile.setImageBitmap(bitmap);
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                imageBytes = stream.toByteArray();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}