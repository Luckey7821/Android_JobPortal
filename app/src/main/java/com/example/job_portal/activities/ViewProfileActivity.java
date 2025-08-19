package com.example.job_portal.activities;


import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.widget.*;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.JobseekerProfile;

public class ViewProfileActivity extends AppCompatActivity {

    TextView tvName, tvEmail, tvDob, tvGender, tvPhone, tvAddress, tvPosition, tvQualification;
    ImageView imgProfile;
    Button btnDelete, btnLogout;

    SQLiteHelper db;
    String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_profile);

        SharedPreferences sp = getSharedPreferences("login_session", MODE_PRIVATE);
        email = sp.getString("email", "");

        db = new SQLiteHelper(this);

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvDob = findViewById(R.id.tvDob);
        tvGender = findViewById(R.id.tvGender);
        tvPhone = findViewById(R.id.tvPhone);
        tvAddress = findViewById(R.id.tvAddress);
        tvPosition = findViewById(R.id.tvCurrentPosition);
        tvQualification = findViewById(R.id.tvQualification);
        imgProfile = findViewById(R.id.imgProfile);
        btnDelete = findViewById(R.id.btnDeleteProfile);
        btnLogout = findViewById(R.id.btnLogout);

        loadProfile();

        btnDelete.setOnClickListener(v -> {
            boolean deleted = db.deleteProfile(email);
            if (deleted) {
                Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                logout();
            } else {
                Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
            }
        });

        btnLogout.setOnClickListener(v -> logout());
    }

    private void loadProfile() {
        JobseekerProfile profile = db.getProfileByEmail(email);
        if (profile != null) {
            tvName.setText(profile.firstName + " " + profile.lastName);
            tvEmail.setText(profile.email);
            tvDob.setText(profile.dob);
            tvGender.setText(profile.gender);
            tvPhone.setText(profile.phone);
            tvAddress.setText(profile.address);
            tvPosition.setText(profile.currentPosition);
            tvQualification.setText(profile.academicQualification);

            if (profile.photoPath != null && !profile.photoPath.isEmpty()) {
                byte[] imageBytes = Base64.decode(profile.photoPath, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                imgProfile.setImageBitmap(bitmap);
            } else {
                imgProfile.setImageResource(R.drawable.default_avatar);
            }
        } else {
            Toast.makeText(this, "Profile not found", Toast.LENGTH_SHORT).show();
        }
    }

    private void logout() {
        SharedPreferences sp = getSharedPreferences("login_session", MODE_PRIVATE);
        sp.edit().clear().apply();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

       }