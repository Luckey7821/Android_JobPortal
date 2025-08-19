package com.example.job_portal.activities;
import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.BitmapFactory;
import android.util.Base64;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;

import java.io.IOException;


import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.job_portal.R;

public class ViewCompanyProfileActivity extends AppCompatActivity {

    private ImageView imgProfile;
    private TextView tvCompanyName, tvLocation, tvPhone, tvEmail;
    private Button btnDelete, btnLogout;

    private SQLiteHelper db;
    private String recruiterEmail;
    private Uri selectedImageUri;






    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_company_profile);
        db = new SQLiteHelper(this);

        SharedPreferences sp = getSharedPreferences("login_session", MODE_PRIVATE);
        recruiterEmail = sp.getString("email", "");

        initViews();
        loadProfile();

        btnDelete.setOnClickListener(v -> deleteProfile());
        btnLogout.setOnClickListener(v -> logout());
    }

    private void initViews() {
        imgProfile = findViewById(R.id.imgProfile);
        tvCompanyName = findViewById(R.id.tvCompanyName);
        tvLocation = findViewById(R.id.tvLocation);
        tvPhone = findViewById(R.id.tvPhone);
        tvEmail = findViewById(R.id.tvEmail);
        btnDelete = findViewById(R.id.btnDeleteProfile);
        btnLogout = findViewById(R.id.btnLogout);
    }


    private Bitmap base64ToBitmap(String base64Str) {
        try {
            byte[] decodedBytes = Base64.decode(base64Str, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void loadProfile() {
        Cursor cursor = db.getCompanyProfile(recruiterEmail);
        if (cursor != null && cursor.moveToFirst()) {
            tvCompanyName.setText(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            tvLocation.setText(cursor.getString(cursor.getColumnIndexOrThrow("location")));
            tvPhone.setText(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
            tvEmail.setText(recruiterEmail);

            String imageBase64 = cursor.getString(cursor.getColumnIndexOrThrow("imageUri"));
            if (imageBase64 != null && !imageBase64.isEmpty()) {
                Bitmap bitmap = base64ToBitmap(imageBase64);
                if (bitmap != null) {
                    imgProfile.setImageBitmap(bitmap);
                } else {
                    imgProfile.setImageResource(R.drawable.ic_baseline_account_circle_24);
                }
            } else {
                imgProfile.setImageResource(R.drawable.ic_baseline_account_circle_24);
            }
            cursor.close();
        } else {
            Toast.makeText(this, "Profile not found", Toast.LENGTH_SHORT).show();
        }
    }



    private void deleteProfile() {
        boolean deleted = db.deleteCompanyProfile(recruiterEmail);
        if (deleted) {
            Toast.makeText(this, "Profile deleted", Toast.LENGTH_SHORT).show();
            logout();
        } else {
            Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void logout() {
        SharedPreferences sp = getSharedPreferences("login_session", MODE_PRIVATE);
        sp.edit().clear().apply();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}