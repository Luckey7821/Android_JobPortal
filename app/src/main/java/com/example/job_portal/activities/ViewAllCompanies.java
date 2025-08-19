package com.example.job_portal.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;


import java.util.ArrayList;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.job_portal.R;
import com.example.job_portal.model.Company;

public class ViewAllCompanies extends AppCompatActivity {

    ListView lvCompanies;
    ArrayList<Company> companyList;
    SQLiteHelper dbHelper;
    String jobseekerEmail;
    CompaniesAdapter adapter;
    EditText etSearchCompany;
    Button btnClearSearch;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_all_companies);

        etSearchCompany = findViewById(R.id.etSearchCompany);
        btnClearSearch = findViewById(R.id.btnClearSearch);

        etSearchCompany.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterCompanies(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnClearSearch.setOnClickListener(v -> {
            etSearchCompany.setText("");
            filterCompanies("");
        });
        lvCompanies = findViewById(R.id.lvCompanies);
        dbHelper = new SQLiteHelper(this);

        SharedPreferences sp = getSharedPreferences("login_session", MODE_PRIVATE);
        jobseekerEmail = sp.getString("email", "");

        loadCompanies();
    }

    private void loadCompanies() {
        companyList = new ArrayList<>();
        Cursor cursor = dbHelper.getAllCompanies();

        while (cursor.moveToNext()) {
            Company company = new Company();
            company.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
            company.setCompanyName(cursor.getString(cursor.getColumnIndexOrThrow("companyName")));
            company.setIndustry(cursor.getString(cursor.getColumnIndexOrThrow("industry")));
            company.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));
            company.setPhone(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
            company.setWebsite(cursor.getString(cursor.getColumnIndexOrThrow("website")));
            company.setIndustry(cursor.getString(cursor.getColumnIndexOrThrow("industry")));
            company.setCompanySize(cursor.getString(cursor.getColumnIndexOrThrow("companySize")));
            company.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
           // company.setLinkedIn(cursor.getString(cursor.getColumnIndexOrThrow("linkedIn")));
            //company.setFacebook(cursor.getString(cursor.getColumnIndexOrThrow("facebook")));
            company.setEstablishedYear(cursor.getString(cursor.getColumnIndexOrThrow("establishedYear")));
            company.setLinkedIn(cursor.getString(cursor.getColumnIndexOrThrow("linkedIn")));


            company.setFacebook(cursor.getString(cursor.getColumnIndexOrThrow("facebook")));
            // 👇 Safe rating retrieval
            float rating = 0f;
            int ratingIndex = cursor.getColumnIndex("rating");
            if (ratingIndex != -1 && !cursor.isNull(ratingIndex)) {
                rating = cursor.getFloat(ratingIndex);
            }
            company.setRating(rating);

            int count = dbHelper.getCompanyRatingCount(company.getEmail());
            company.setRatingCount(count);


            companyList.add(company);
        }

        adapter = new CompaniesAdapter(this, companyList);
        lvCompanies.setAdapter(adapter);
    }


    private void filterCompanies(String keyword) {
        ArrayList<Company> filteredList = new ArrayList<>();

        for (Company company : companyList) {
            if (
                    company.getCompanyName().toLowerCase().contains(keyword.toLowerCase()) ||
                            company.getLocation().toLowerCase().contains(keyword.toLowerCase()) ||
                            company.getIndustry().toLowerCase().contains(keyword.toLowerCase())
            ) {
                filteredList.add(company);
            }
        }

        adapter = new CompaniesAdapter(this, filteredList);
        lvCompanies.setAdapter(adapter);
    }


    class CompaniesAdapter extends BaseAdapter {
        Context context;
        ArrayList<Company> companies;

        public CompaniesAdapter(Context context, ArrayList<Company> companies) {
            this.context = context;
            this.companies = companies;
        }

        @Override
        public int getCount() {
            return companies.size();
        }

        @Override
        public Object getItem(int i) {
            return companies.get(i);
        }

        @Override
        public long getItemId(int i) {
            return i;
        }

        @Override
        public View getView(int i, View view, ViewGroup viewGroup) {
            if (view == null) {
                LayoutInflater inflater = LayoutInflater.from(context);
                view = inflater.inflate(R.layout.item_company_row, viewGroup, false);
            }

            TextView tvName = view.findViewById(R.id.tvCompanyName);
            TextView tvLocation = view.findViewById(R.id.tvCompanyLocation);
            TextView tvIndustry = view.findViewById(R.id.tvCompanyIndustry);
//            TextView tvFacebook = findViewById(R.id.tvCompanyFacebook);
//            TextView tvLinkedIn = findViewById(R.id.tvCompanyLinkedIn);
//            tvFacebook.setMovementMethod(LinkMovementMethod.getInstance());
//            tvLinkedIn.setMovementMethod(LinkMovementMethod.getInstance());
            TextView tvPhone = view.findViewById(R.id.tvCompanyPhone);
            TextView tvWebsite = view.findViewById(R.id.tvCompanyWebsite);
            TextView tvSize = view.findViewById(R.id.tvCompanySize);
            TextView tvEstablished = view.findViewById(R.id.tvCompanyEstablished);
            TextView tvRating = view.findViewById(R.id.tvCompanyRating);
            Button btnRate = view.findViewById(R.id.btnRate);

            Company company = companies.get(i);

            tvName.setText("🏢Name: " + company.getCompanyName());
            tvLocation.setText("📍Location: " + company.getLocation());
            tvIndustry.setText("🏭Industry: " + company.getIndustry());
            tvPhone.setText("📞Phone: " + company.getPhone());
            tvWebsite.setText("🌐Website: " + company.getWebsite());
            tvSize.setText("👥companySize: " + company.getCompanySize());
            tvEstablished.setText("📆Established: " + company.getEstablishedYear());

            tvRating.setText("⭐ " + company.getRating());

//            tvFacebook.setText(company.getFacebook());
//            tvFacebook.setMovementMethod(LinkMovementMethod.getInstance());
//
//            tvLinkedIn.setText(company.getLinkedIn());
//            tvLinkedIn.setMovementMethod(LinkMovementMethod.getInstance());

            btnRate.setOnClickListener(v -> showRatingDialog(company.getEmail()));

            return view;
        }
    }

    private void showRatingDialog(String companyEmail) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Submit Your Rating");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_rating_input, null);
        RatingBar ratingBar = view.findViewById(R.id.ratingBarInput);

        builder.setView(view);

        builder.setPositiveButton("Submit", (dialog, which) -> {
            float rating = ratingBar.getRating();
            dbHelper.insertOrUpdateCompanyRating(jobseekerEmail, companyEmail, rating);
            dbHelper.updateCompanyAverageRating(companyEmail);
            Toast.makeText(this, "Rating submitted", Toast.LENGTH_SHORT).show();
            loadCompanies(); // Refresh list
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}