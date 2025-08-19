package com.example.job_portal.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.job_portal.R;
import com.example.job_portal.adapter.CompaniesAdapter;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.Company;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class CompanyManagementActivity extends AppCompatActivity {

    private RecyclerView recyclerCompanies;
    private SearchView searchView;
    private Spinner spinnerSort;
    private CompaniesAdapter adapter;
    private SQLiteHelper dbHelper;
    private List<Company> companyList, filteredList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_management);

        recyclerCompanies = findViewById(R.id.recyclerCompanies);
        searchView = findViewById(R.id.searchView);
        spinnerSort = findViewById(R.id.spinnerSort);

        dbHelper = new SQLiteHelper(this);
        companyList = dbHelper.getAllCompany();
        filteredList = new ArrayList<>(companyList);
        Log.d("CompanyCheck", "Total companies from DB: " + companyList.size());


        recyclerCompanies.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CompaniesAdapter(this, filteredList, new CompaniesAdapter.OnCompanyActionListener() {
            @Override
            public void onViewClicked(Company company) {
                showCompanyDetails(company);
            }

            @Override
            public void onBlockClicked(Company company) {
                boolean newBlockStatus = !company.isBlocked();
                dbHelper.setCompanyBlocked(company.getEmail(), newBlockStatus);
                loadCompanies();
                Toast.makeText(CompanyManagementActivity.this,
                        newBlockStatus ? "Company Blocked" : "Company Unblocked",
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDeleteClicked(Company company) {
                confirmAndDelete(company);
            }
        });
        recyclerCompanies.setAdapter(adapter);

        setupSearch();
        setupSort();
    }

    private void loadCompanies() {
        companyList = dbHelper.getAllCompany();
        filteredList = new ArrayList<>(companyList);
        adapter.updateList(filteredList);
    }

    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterCompanies(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterCompanies(newText);
                return true;
            }
        });
    }

    private void filterCompanies(String keyword) {
        filteredList.clear();
        for (Company c : companyList) {
            if (c.getCompanyName().toLowerCase().contains(keyword.toLowerCase())) {
                filteredList.add(c);
            }
        }
        adapter.updateList(filteredList);
    }

    private void setupSort() {
        String[] sortOptions = {"Name", "Rating"};
        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sortOptions);
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(adapterSpinner);

        spinnerSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                if (position == 0) {
                    Collections.sort(filteredList, new Comparator<Company>() {
                        @Override
                        public int compare(Company c1, Company c2) {
                            return c1.getCompanyName().toLowerCase().compareTo(c2.getCompanyName().toLowerCase());
                        }
                    });
                } else {
                    Collections.sort(filteredList, (a, b) -> Float.compare(b.getRating(), a.getRating()));
                }
                adapter.updateList(filteredList);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void confirmAndDelete(Company company) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Company")
                .setMessage("Are you sure you want to delete " + company.getCompanyName() + "?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    dbHelper.deleteCompany(company.getEmail());
                    loadCompanies();
                    Toast.makeText(this, "Company deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void showCompanyDetails(Company company) {
        String details = "Name: " + company.getCompanyName()
                + "\nEmail: " + company.getEmail()
                + "\nPhone: " + company.getPhone()
                + "\nIndustry: " + company.getIndustry()
                + "\nSize: " + company.getCompanySize()
                + "\nLocation: " + company.getLocation()
                + "\nWebsite: " + company.getWebsite()
                + "\nRating: " + company.getRating()
                + "\nTotal Ratings: " + company.getRatingCount()
                + "\nStatus: " + (company.isBlocked() ? "Blocked" : "Active");

        new AlertDialog.Builder(this)
                .setTitle("Company Details")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }
}
