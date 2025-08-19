package com.example.job_portal.activities;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.JobseekerProfile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;


public class JobseekerProfileActivity extends AppCompatActivity {



    private static final int PICK_IMAGE_REQUEST = 1;

    EditText etFirstName, etLastName, etDob, etGender, etPhone, etAddress, etPosition, etQualification;
    ImageView imgPhoto;
    Button btnUpload, btnSave;

    SQLiteHelper db;
    String email;
    Bitmap selectedBitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_jobseeker_profile);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etDob = findViewById(R.id.etDob);
        etGender = findViewById(R.id.etGender);
        etPhone = findViewById(R.id.etPhone);
        etAddress = findViewById(R.id.etAddress);
        etPosition = findViewById(R.id.etCurrentPosition);
        etQualification = findViewById(R.id.etAcademicQualification);
        imgPhoto = findViewById(R.id.imgPhoto);
        btnUpload = findViewById(R.id.btnUploadPhoto);
        btnSave = findViewById(R.id.btnSaveProfile);

        db = new SQLiteHelper(this);
        SharedPreferences sp = getSharedPreferences("login_session", MODE_PRIVATE);
        email = sp.getString("email", "");

        btnUpload.setOnClickListener(v -> pickImage());
        btnSave.setOnClickListener(v -> saveProfile());

        loadProfileIfExists();
    }

    private void loadProfileIfExists() {
        JobseekerProfile profile = db.getProfileByEmail(email);
        if (profile != null) {
            etFirstName.setText(profile.firstName);
            etLastName.setText(profile.lastName);
            etDob.setText(profile.dob);
            etGender.setText(profile.gender);
            etPhone.setText(profile.phone);
            etAddress.setText(profile.address);
            etPosition.setText(profile.currentPosition);
            etQualification.setText(profile.academicQualification);

            if (profile.photoPath != null && !profile.photoPath.isEmpty()) {
                byte[] imageBytes = Base64.decode(profile.photoPath, Base64.DEFAULT);
                selectedBitmap = android.graphics.BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                imgPhoto.setImageBitmap(selectedBitmap);
            }
        }
    }

    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            try {
                selectedBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                imgPhoto.setImageBitmap(selectedBitmap);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Image load failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveProfile() {
        String first = etFirstName.getText().toString().trim();
        String last = etLastName.getText().toString().trim();
        String dob = etDob.getText().toString().trim();
        String gender = etGender.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String position = etPosition.getText().toString().trim();
        String qualification = etQualification.getText().toString().trim();

        if (first.isEmpty() || last.isEmpty() || dob.isEmpty() || gender.isEmpty() || phone.isEmpty() ||
                address.isEmpty() || position.isEmpty() || qualification.isEmpty() || selectedBitmap == null) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String imageBase64 = bitmapToBase64(selectedBitmap);

        JobseekerProfile profile = new JobseekerProfile(0, first, last, dob, gender, email, phone, address, position, qualification, imageBase64);
        boolean result;

        if (db.getProfileByEmail(email) != null) {
            result = db.updateProfile(profile);
        } else {
            result = db.insertProfile(profile);
        }

        if (result) {
            Toast.makeText(this, "Profile saved", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Save failed", Toast.LENGTH_SHORT).show();
        }
    }

    private String bitmapToBase64(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        return Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);
    }
    }