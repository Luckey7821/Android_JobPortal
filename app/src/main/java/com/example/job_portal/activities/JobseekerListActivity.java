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
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;

import java.util.ArrayList;
public class JobseekerListActivity extends AppCompatActivity {
    ListView listView;
    ArrayList<String> emailList = new ArrayList<>();
    ArrayList<String> nameList = new ArrayList<>();
    SQLiteHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_jobseeker_list);

        listView = findViewById(R.id.jobseekerListView);
        db = new SQLiteHelper(this);

        loadJobseekers();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedEmail = emailList.get(position);
            Intent intent = new Intent(this, RecruiterViewCVActivity.class);
            intent.putExtra("jobseeker_email", selectedEmail);
            startActivity(intent);
        });
    }

    private void loadJobseekers() {
        Cursor cursor = db.getAllJobseekers(); // ✅ make sure this method exists
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                nameList.add(name + "\n(" + email + ")");
                emailList.add(email);
            } while (cursor.moveToNext());
        }

        if (nameList.isEmpty()) {
            Toast.makeText(this, "No jobseekers found!", Toast.LENGTH_SHORT).show();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, nameList);
        listView.setAdapter(adapter);
    }
}