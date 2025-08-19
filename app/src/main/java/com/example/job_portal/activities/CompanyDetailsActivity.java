package com.example.job_portal.activities;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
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

public class CompanyDetailsActivity extends AppCompatActivity {


    EditText etCompanyName, etCompanyEmail, etCompanyPhone, etCompanyWebsite,
            etEstablishedYear, etCompanyLocation, etCompanyDescription,
            etCompanyLinkedIn, etCompanyFacebook, etCompanyRegNo, etCompanyRating;
    Spinner spinnerIndustry, spinnerSize;
    Button btnSave, btnUpdate, btnDelete;
    LinearLayout ratingsContainer;
    LinearLayout savedCompaniesContainer;

    SQLiteHelper db;
    String recruiterEmail;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_company_details);



        db = new SQLiteHelper(this);

        // Get logged in recruiter email from SharedPreferences
        SharedPreferences sp = getSharedPreferences("login_session", MODE_PRIVATE);
        recruiterEmail = sp.getString("email", "");

        initViews();
        setupSpinners();
        loadCompanyDetails(recruiterEmail);
        loadRatings(recruiterEmail);
        savedCompaniesContainer = findViewById(R.id.savedCompaniesContainer);


        btnSave.setOnClickListener(v -> saveCompany());
        btnUpdate.setOnClickListener(v -> updateCompany());
        btnDelete.setOnClickListener(v -> confirmDeleteCompany());
    }

    private void initViews() {
        etCompanyName = findViewById(R.id.etCompanyName);
        etCompanyEmail = findViewById(R.id.etCompanyEmail);
        etCompanyPhone = findViewById(R.id.etCompanyPhone);
        etCompanyWebsite = findViewById(R.id.etCompanyWebsite);
        etEstablishedYear = findViewById(R.id.etEstablishedYear);
        etCompanyLocation = findViewById(R.id.etCompanyLocation);
        etCompanyDescription = findViewById(R.id.etCompanyDescription);
        etCompanyLinkedIn = findViewById(R.id.etCompanyLinkedIn);
        etCompanyFacebook = findViewById(R.id.etCompanyFacebook);
        etCompanyRegNo = findViewById(R.id.etCompanyRegNo);
        etCompanyRating = findViewById(R.id.etCompanyRating);
        etCompanyEmail.setEnabled(false); // read-only

        spinnerIndustry = findViewById(R.id.spinnerIndustry);
        spinnerSize = findViewById(R.id.spinnerSize);

        btnSave = findViewById(R.id.btnSaveCompany);
        btnUpdate = findViewById(R.id.btnUpdateCompany);
        btnDelete = findViewById(R.id.btnDeleteCompany);

        ratingsContainer = new LinearLayout(this);
        ratingsContainer.setOrientation(LinearLayout.VERTICAL);
        ((LinearLayout) findViewById(R.id.main)).addView(ratingsContainer);
    }

    private void loadCompanyDetails(String email) {
        Cursor cursor = db.getCompanyDetails(email);
        if (cursor != null && cursor.moveToFirst()) {
            etCompanyName.setText(cursor.getString(cursor.getColumnIndexOrThrow("companyName")));
            etCompanyEmail.setText(cursor.getString(cursor.getColumnIndexOrThrow("email")));
            etCompanyPhone.setText(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
            etCompanyWebsite.setText(cursor.getString(cursor.getColumnIndexOrThrow("website")));
            etEstablishedYear.setText(cursor.getString(cursor.getColumnIndexOrThrow("establishedYear")));
            etCompanyLocation.setText(cursor.getString(cursor.getColumnIndexOrThrow("location")));
            etCompanyDescription.setText(cursor.getString(cursor.getColumnIndexOrThrow("description")));
            etCompanyLinkedIn.setText(cursor.getString(cursor.getColumnIndexOrThrow("linkedIn")));
            etCompanyFacebook.setText(cursor.getString(cursor.getColumnIndexOrThrow("facebook")));
            etCompanyRegNo.setText(cursor.getString(cursor.getColumnIndexOrThrow("registrationNumber")));
            etCompanyRating.setText(cursor.getString(cursor.getColumnIndexOrThrow("rating")));
            cursor.close();
        }
    }



    private boolean companyExists(String email) {
        Cursor cursor = db.getCompanyDetails(email);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return exists;
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> industryAdapter = ArrayAdapter.createFromResource(this,
                R.array.industry_array, android.R.layout.simple_spinner_item);
        industryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerIndustry.setAdapter(industryAdapter);

        ArrayAdapter<CharSequence> sizeAdapter = ArrayAdapter.createFromResource(this,
                R.array.size_array, android.R.layout.simple_spinner_item);
        sizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSize.setAdapter(sizeAdapter);
    }
    private void saveCompany() {
        // Validate input
        if (TextUtils.isEmpty(etCompanyName.getText().toString())) {
            Toast.makeText(this, "Please enter company name", Toast.LENGTH_SHORT).show();
            return;
        }
        if (spinnerIndustry.getSelectedItem() == null || spinnerSize.getSelectedItem() == null) {
            Toast.makeText(this, "Please select industry and size", Toast.LENGTH_SHORT).show();
            return;
        }

        // Try-catch to catch DB errors
        try {
            boolean success = db.insertCompany(
                    recruiterEmail,
                    etCompanyName.getText().toString(),
                    etCompanyPhone.getText().toString(),
                    etCompanyWebsite.getText().toString(),
                    spinnerIndustry.getSelectedItem().toString(),
                    spinnerSize.getSelectedItem().toString(),
                    etEstablishedYear.getText().toString(),
                    etCompanyLocation.getText().toString(),
                    etCompanyDescription.getText().toString(),
                    etCompanyLinkedIn.getText().toString(),
                    etCompanyFacebook.getText().toString(),
                    etCompanyRegNo.getText().toString(),
                    "0.0"
            );

            if (success) {
                Toast.makeText(this, "Company saved", Toast.LENGTH_SHORT).show();
                loadCompanyDetails(recruiterEmail);
            } else {
                Toast.makeText(this, "Failed to save company. Maybe already exists?", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error saving company: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();  // Log exception for debugging
        }
    }




    private void updateCompany() {
        boolean success = db.updateCompany(
                recruiterEmail,
                etCompanyName.getText().toString(),
                etCompanyPhone.getText().toString(),
                etCompanyWebsite.getText().toString(),
                spinnerIndustry.getSelectedItem().toString(),
                spinnerSize.getSelectedItem().toString(),
                etEstablishedYear.getText().toString(),
                etCompanyLocation.getText().toString(),
                etCompanyDescription.getText().toString(),
                etCompanyLinkedIn.getText().toString(),
                etCompanyFacebook.getText().toString(),
                etCompanyRegNo.getText().toString(),
                etCompanyRating.getText().toString()
        );
        if (success) {
            Toast.makeText(this, "Company updated", Toast.LENGTH_SHORT).show();
            loadCompanyDetails(recruiterEmail);
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDeleteCompany() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Company")
                .setMessage("Are you sure you want to delete your company?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    boolean deleted = db.deleteCompany(recruiterEmail);
                    if (deleted) {
                        Toast.makeText(this, "Company deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "No company found!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadRatings(String companyEmail) {
        Cursor cursor = db.getCompanyRatings(companyEmail);

        ratingsContainer.removeAllViews();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String jobseekerEmail = cursor.getString(cursor.getColumnIndexOrThrow("jobseeker_email"));
                float rating = cursor.getFloat(cursor.getColumnIndexOrThrow("rating"));

                TextView tv = new TextView(this);
                tv.setText("⭐ " + rating + " by " + jobseekerEmail);
                ratingsContainer.addView(tv);
            } while (cursor.moveToNext());
            cursor.close();
        }
    }

    // New method to load all saved companies from DB and show below buttons
    private void loadSavedCompanies() {
        savedCompaniesContainer.removeAllViews();

        Cursor cursor = db.getAllCompanies();  // তোমার DB helper এ এই মেথড থাকতে হবে যা সব কোম্পানি রিটার্ন করে
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String name = cursor.getString(cursor.getColumnIndexOrThrow("companyName"));
                String location = cursor.getString(cursor.getColumnIndexOrThrow("location"));
                String industry = cursor.getString(cursor.getColumnIndexOrThrow("industry"));
                String rating = cursor.getString(cursor.getColumnIndexOrThrow("rating"));

                // কার্ড বা লিস্ট আইটেমের মত TextView
                TextView tv = new TextView(this);
                tv.setText(name + "\n📍 " + location + " | 🏭 " + industry + " | ⭐ " + rating);
                tv.setTextSize(16);
                tv.setPadding(16, 16, 16, 16);
                tv.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);
                tv.setTextColor(getResources().getColor(android.R.color.black));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                params.setMargins(0, 0, 0, 16);
                tv.setLayoutParams(params);

                savedCompaniesContainer.addView(tv);
            } while (cursor.moveToNext());
            cursor.close();
        }
    }


}