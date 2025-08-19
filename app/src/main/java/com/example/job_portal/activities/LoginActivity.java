package com.example.job_portal.activities;
import com.example.job_portal.utils.SessionManager;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    TextView tvRegister;
    SQLiteHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        dbHelper = new SQLiteHelper(this);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Cursor cursor = dbHelper.loginUser(email, password);
            if (cursor.moveToFirst()) {
                String role = cursor.getString(cursor.getColumnIndexOrThrow("role")).trim().toLowerCase();
                String loggedInEmail = cursor.getString(cursor.getColumnIndexOrThrow("email"));


                // ✅ Add SessionManager code here
                SessionManager session = new SessionManager(this);
                session.createLoginSession(loggedInEmail, role);

                // ✅ Save email in SharedPreferences
                SharedPreferences sp = getSharedPreferences("login_session", MODE_PRIVATE);
             SharedPreferences.Editor editor = sp.edit();
              editor.putString("email", loggedInEmail);
                editor.putString("role", role);
                editor.apply();

                //String role = cursor.getString(cursor.getColumnIndexOrThrow("role"));
                Toast.makeText(this, "Login Successful as " + role, Toast.LENGTH_SHORT).show();

                // Navigate to role-based dashboard
                switch (role) {
                    case "jobseeker":
                        Toast.makeText(this, "Navigating to Jobseeker Dashboard...",
                                Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(this, JobseekerDashboardActivity.class);
                        startActivity(intent);


                        //startActivity(new Intent(this, JobseekerDashboardActivity.class));
                        break;
                    case "recruiter":
                        startActivity(new Intent(this, RecruiterDashboardActivity.class));
                        break;
                    case "admin":
                        startActivity(new Intent(this, AdminDashboardActivity.class));
                        break;
                    default:
                        Toast.makeText(this, "Unknown role: " + role, Toast.LENGTH_SHORT).show();
                }

//                switch (role) {
//                    case "Jobseeker":
//                        startActivity(new Intent(this, JobseekerDashboardActivity.class));
//                        break;
//                    case "Recruiter":
//                        startActivity(new Intent(this, RecruiterDashboardActivity.class));
//                        break;
//                    case "Admin":
//                        startActivity(new Intent(this, AdminDashboardActivity.class));
//                        break;
//                    default:
//                        Toast.makeText(this, "Unknown role!", Toast.LENGTH_SHORT).show();
//                }
                finish();
            } else {
                Toast.makeText(this, "Invalid email or password!", Toast.LENGTH_SHORT).show();
            }
        });

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegistrationActivity.class));
            finish();
        });
    }

//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
//    }
}