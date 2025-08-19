package com.example.job_portal.activities;
import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.example.job_portal.R;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;

public class CompanyProfileActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int PERMISSION_REQUEST_CODE = 100;

    private EditText etName, etPhone, etLocation;
    private ImageView imgProfile;
    private Button btnUpload, btnSave;

    private Bitmap selectedBitmap;
    private SQLiteHelper db;
    private String recruiterEmail;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_company_profile);


        etName = findViewById(R.id.etCompanyName);
        etPhone = findViewById(R.id.etPhone);
        etLocation = findViewById(R.id.etLocation);
        imgProfile = findViewById(R.id.imgProfile);
        btnUpload = findViewById(R.id.btnSelectImage);
        btnSave = findViewById(R.id.btnSaveProfile);

        db = new SQLiteHelper(this);

        SharedPreferences sp = getSharedPreferences("login_session", MODE_PRIVATE);
        recruiterEmail = sp.getString("email", "");

        // Load existing profile if any, to show on screen (edit mode)
        loadExistingProfile();

        btnUpload.setOnClickListener(v -> {
            checkAndRequestPermissions();
            openImagePicker();
        });

        btnSave.setOnClickListener(v -> saveCompanyProfile());
    }

    private void loadExistingProfile() {
        var cursor = db.getCompanyProfile(recruiterEmail);
        if (cursor != null && cursor.moveToFirst()) {
            etName.setText(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            etPhone.setText(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
            etLocation.setText(cursor.getString(cursor.getColumnIndexOrThrow("location")));
            String imageBase64 = cursor.getString(cursor.getColumnIndexOrThrow("imageUri"));
            if (imageBase64 != null && !imageBase64.isEmpty()) {
                Bitmap bitmap = base64ToBitmap(imageBase64);
                if (bitmap != null) {
                    selectedBitmap = bitmap;
                    imgProfile.setImageBitmap(bitmap);
                }
            }
            cursor.close();
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    private void checkAndRequestPermissions() {
        List<String> permissionsNeeded = new ArrayList<>();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.READ_MEDIA_IMAGES);
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            }
        }

        if (!permissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    permissionsNeeded.toArray(new String[0]),
                    PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            try {
                selectedBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                imgProfile.setImageBitmap(selectedBitmap);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveCompanyProfile() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String location = etLocation.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || location.isEmpty() || selectedBitmap == null) {
            Toast.makeText(this, "Please fill all fields and upload an image", Toast.LENGTH_SHORT).show();
            return;
        }

        String imageBase64 = bitmapToBase64(selectedBitmap);

        // Check if profile exists to decide insert or update
        var cursor = db.getCompanyProfile(recruiterEmail);
        boolean success;
        if (cursor != null && cursor.moveToFirst()) {
            // Update
            success = db.updateCompanyProfile(recruiterEmail, name, location, phone, imageBase64);
            cursor.close();
        } else {
            // Insert new
            success = db.insertCompanyProfile(recruiterEmail, name, phone, location, imageBase64);
        }

        if (success) {
            Toast.makeText(this, "Profile saved successfully", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save profile", Toast.LENGTH_SHORT).show();
        }
    }

    private String bitmapToBase64(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        byte[] imageBytes = baos.toByteArray();
        return Base64.encodeToString(imageBytes, Base64.DEFAULT);
    }

    private Bitmap base64ToBitmap(String base64Str) {
        try {
            byte[] decodedBytes = Base64.decode(base64Str, Base64.DEFAULT);
            return android.graphics.BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return null;
        }
    }
}