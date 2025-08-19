package com.example.job_portal.database;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.job_portal.model.Company;
import com.example.job_portal.model.JobPost;
import com.example.job_portal.model.JobseekerProfile;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;


public class SQLiteHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "JobPortal.db";
    public static final int DB_VERSION = 3;

    public SQLiteHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUserTable = "CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "email TEXT UNIQUE, " +
                "password TEXT, " +
                "role TEXT, " +
                "status TEXT DEFAULT 'active', " +
                "registration_date TEXT)";

        db.execSQL(createUserTable);

        // Add this profile table creation SQL here:
        // Table creation (put inside onCreate(SQLiteDatabase db))
        String createProfileTable = "CREATE TABLE IF NOT EXISTS profile (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "firstName TEXT, " +
                "lastName TEXT, " +
                "dob TEXT, " +
                "gender TEXT, " +
                "email TEXT UNIQUE, " +
                "phone TEXT, " +
                "address TEXT, " +
                "currentPosition TEXT, " +
                "academicQualification TEXT, " +
                "photoPath TEXT)";
        db.execSQL(createProfileTable);


        db.execSQL("CREATE TABLE job_posts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "description TEXT, " +
                "company TEXT, " +
                "location TEXT, " +

                "postedBy TEXT, "+
                "category TEXT, " +
                "education TEXT, " +
                "salary TEXT, " +
                "skills TEXT, " +
                "experience TEXT, " +
                "deadline TEXT)");

        // Applications table with application_status column
        db.execSQL("CREATE TABLE applications (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "jobId INTEGER, " +
                "jobseekerEmail TEXT, " +
                "application_status TEXT DEFAULT 'Pending', " +
                "coverLetter TEXT, " +
                "cvPath TEXT," +
                "objective TEXT, " +
                "name TEXT, " +
                "motherName TEXT, " +
                "fatherName TEXT, " +
                "phone TEXT, " +
                "presentAddress TEXT, " +
                "permanentAddress TEXT, " +
                "education TEXT, " +
                "skill TEXT, " +
                "experience TEXT, " +
                "currentPosition TEXT, " +
                "projectUrl TEXT)");


        db.execSQL("CREATE TABLE wishlist (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "jobId INTEGER, " +
                "jobseekerEmail TEXT)");

        // ✅ Create company table
        db.execSQL("CREATE TABLE companies (" +
                "email TEXT PRIMARY KEY, " +
                "companyName TEXT, " +
                "phone TEXT, " +
                "website TEXT, " +
                "industry TEXT, " +
                "companySize TEXT, " +
                "establishedYear TEXT, " +
                "location TEXT, " +
                "description TEXT, " +
                "linkedIn TEXT, " +
                "facebook TEXT, " +
                "registrationNumber TEXT, " +
                "rating REAL DEFAULT 0" +
                ");");


        db.execSQL("CREATE TABLE company_ratings (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "jobseeker_email TEXT, " +
                "company_email TEXT, " +
                "rating REAL, " +
                "rating_date TEXT" +
                ");");

        db.execSQL("CREATE TABLE company_profile (" +
                "email TEXT PRIMARY KEY," +
                "name TEXT," +
                "phone TEXT," +
                "location TEXT," +
                "imageUri TEXT" +
                ");");

        // CV table
        db.execSQL("CREATE TABLE cvcreate (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT, email TEXT UNIQUE, fathername TEXT, mothername TEXT, phone TEXT," +
                "presentaddress TEXT, permanentaddress TEXT, shortintro TEXT, image BLOB," +
                "skill TEXT, education TEXT, experience TEXT, projecturl TEXT, nid TEXT," +
                "gender TEXT, religion TEXT, nationality TEXT)");

        // Rating table
        db.execSQL("CREATE TABLE cvrating (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "jobseeker_email TEXT, recruiter_email TEXT, rating INTEGER)");



    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS profile");
        db.execSQL("DROP TABLE IF EXISTS job_posts");
        db.execSQL("DROP TABLE IF EXISTS applications");
        db.execSQL("DROP TABLE IF EXISTS wishlist");
        db.execSQL("DROP TABLE IF EXISTS companies");
        db.execSQL("DROP TABLE IF EXISTS company_ratings");
        db.execSQL("DROP TABLE IF EXISTS company_profile");
        db.execSQL("DROP TABLE IF EXISTS cvcreate");
        db.execSQL("DROP TABLE IF EXISTS cvrating");



        onCreate(db);
    }

//3 method added for companymanagement and job management for admin
@Override
public void onOpen(SQLiteDatabase db) {
    super.onOpen(db);
    updateTablesIfNeeded(db); // safe column add logic call

}
    private void updateTablesIfNeeded(SQLiteDatabase db) {
        // Add isBlocked column to companies table if missing
        if (!columnExists(db, "companies", "isBlocked")) {
            db.execSQL("ALTER TABLE companies ADD COLUMN isBlocked INTEGER DEFAULT 0");
        }

        // Add applied_date column to applications table if missing
        if (!columnExists(db, "applications", "applied_date")) {
            db.execSQL("ALTER TABLE applications ADD COLUMN applied_date TEXT");
        }

        // Add more columns as needed in the future
    }
    private boolean columnExists(SQLiteDatabase db, String tableName, String columnName) {
        Cursor cursor = db.rawQuery("PRAGMA table_info(" + tableName + ")", null);
        boolean exists = false;
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String currentColumn = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                if (currentColumn.equals(columnName)) {
                    exists = true;
                    break;
                }
            }
            cursor.close();
        }
        return exists;
    }


    // Insert or Update CV
    public boolean insertOrUpdateCV(ContentValues values, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM cvcreate WHERE email = ?", new String[]{email});
        long result;
        if (cursor.moveToFirst()) {
            result = db.update("cvcreate", values, "email = ?", new String[]{email});
        } else {
            result = db.insert("cvcreate", null, values);
        }
        return result != -1;
    }

    // Get CV by email
    public Cursor getCVByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM cvcreate WHERE email = ?", new String[]{email});
    }

    // Insert recruiter rating
    public boolean insertRating(String jobseekerEmail, String recruiterEmail, int rating) {
        if (hasRecruiterRated(jobseekerEmail, recruiterEmail)) return false;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("jobseeker_email", jobseekerEmail);
        values.put("recruiter_email", recruiterEmail);
        values.put("rating", rating);
        long result = db.insert("cvrating", null, values);
        return result != -1;
    }

    // Check if recruiter already rated
    public boolean hasRecruiterRated(String jobseekerEmail, String recruiterEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM cvrating WHERE jobseeker_email = ? AND recruiter_email = ?", new String[]{jobseekerEmail, recruiterEmail});
        return cursor.moveToFirst();
    }

    // Get average rating for a jobseeker
    public float getAverageRating(String jobseekerEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT AVG(rating) FROM cvrating WHERE jobseeker_email = ?", new String[]{jobseekerEmail});
        if (cursor.moveToFirst()) {
            return cursor.getFloat(0);
        }
        return 0;
    }

    // Get total number of ratings
    public int getTotalRatings(String jobseekerEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM cvrating WHERE jobseeker_email = ?", new String[]{jobseekerEmail});
        if (cursor.moveToFirst()) {
            return cursor.getInt(0);
        }
        return 0;
    }
    public Cursor getAllJobseekers() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT name, email FROM users WHERE role = 'jobseeker'", null);
    }




    // Insert

    public boolean insertCompanyProfile(String email, String name, String phone, String location, String imageBase64) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("email", email);
        values.put("name", name);
        values.put("phone", phone);
        values.put("location", location);
        values.put("imageUri", imageBase64);
        long result = db.insert("company_profile", null, values);
        return result != -1;
    }




    // Get company profile by email
    public Cursor getCompanyProfile(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM company_profile WHERE email = ?", new String[]{email});
    }

    // Update company profile
    public boolean updateCompanyProfile(String email, String name, String location, String phone, String imageUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("location", location);
        values.put("phone", phone);
        values.put("imageUri", imageUri);
        int rows = db.update("company_profile", values, "email = ?", new String[]{email});
        return rows > 0;
    }

    // Delete company profile
    public boolean deleteCompanyProfile(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete("company_profile", "email = ?", new String[]{email});
        return rows > 0;
    }



    public Cursor getCompanyRatings(String companyEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM company_ratings WHERE company_email = ?", new String[]{companyEmail});
    }


    public void insertOrUpdateCompanyRating(String jobseekerEmail, String companyEmail, float rating) {
        // Allow only 2, 3, or 5 star ratings
        if (rating != 2f && rating != 3f && rating != 5f) {
            return; // Invalid rating, skip insert
        }

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM company_ratings WHERE jobseeker_email = ? AND company_email = ?",
                new String[]{jobseekerEmail, companyEmail});

        ContentValues values = new ContentValues();
        values.put("jobseeker_email", jobseekerEmail);
        values.put("company_email", companyEmail);
        values.put("rating", rating);
        values.put("rating_date", String.valueOf(System.currentTimeMillis()));

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                // Update existing rating
                db.update("company_ratings", values, "jobseeker_email = ? AND company_email = ?", new String[]{jobseekerEmail, companyEmail});
            } else {
                // Insert new rating
                db.insert("company_ratings", null, values);
            }
            cursor.close();
        } else {
            // If cursor is null, insert new just in case
            db.insert("company_ratings", null, values);
        }

        updateCompanyAverageRating(companyEmail);
    }





    public int getCompanyRatingCount(String companyEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM company_ratings WHERE company_email = ?", new String[]{companyEmail});
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }


    public void updateCompanyAverageRating(String companyEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT AVG(rating) FROM company_ratings WHERE company_email = ?", new String[]{companyEmail});
        if (cursor != null && cursor.moveToFirst()) {
            float avg = cursor.getFloat(0);
            cursor.close();

            ContentValues values = new ContentValues();
            values.put("rating", avg);  // সরাসরি float, String.valueOf(avg) না

            db = this.getWritableDatabase();
            db.update("companies", values, "email = ?", new String[]{companyEmail});
        }
    }





    // ✅ Insert company details
    public boolean insertCompany(String email, String name, String phone, String website, String industry,
                                 String size, String year, String location, String desc,
                                 String linkedIn, String facebook, String regNo, String rating) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("email", email);
        values.put("companyName", name);
        values.put("phone", phone);
        values.put("website", website);
        values.put("industry", industry);
        values.put("companySize", size);
        values.put("establishedYear", year);
        values.put("location", location);
        values.put("description", desc);
        values.put("linkedIn", linkedIn);
        values.put("facebook", facebook);
        values.put("registrationNumber", regNo);
        values.put("rating", rating);
        long result = db.insert("companies", null, values);
        return result != -1;
    }

    // ✅ Update company details
    public boolean updateCompany(String email, String name, String phone, String website, String industry,
                                 String size, String year, String location, String desc,
                                 String linkedIn, String facebook, String regNo, String rating) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("companyName", name);
        values.put("phone", phone);
        values.put("website", website);
        values.put("industry", industry);
        values.put("companySize", size);
        values.put("establishedYear", year);
        values.put("location", location);
        values.put("description", desc);
        values.put("linkedIn", linkedIn);
        values.put("facebook", facebook);
        values.put("registrationNumber", regNo);
        values.put("rating", rating);
        int result = db.update("companies", values, "email = ?", new String[]{email});
        return result > 0;
    }

    // ✅ Delete company
    public boolean deleteCompany(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete("companies", "email = ?", new String[]{email});
        return result > 0;
    }

    // ✅ Get single recruiter company
    public Cursor getCompanyDetails(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM companies WHERE email = ?", new String[]{email});
    }

    // ✅ Get all companies (for jobseekers)
    public Cursor getAllCompanies() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM companies", null);
    }



    // Optional: Add 'application_status' column if missing (safe update without dropping DB)
    public void addApplicationStatusColumnIfNotExists() {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("PRAGMA table_info(applications)", null);
        boolean exists = false;
        if (cursor.moveToFirst()) {
            do {
                String columnName = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                if (columnName.equals("application_status")) {
                    exists = true;
                    break;
                }
            } while (cursor.moveToNext());
        }
        cursor.close();

        if (!exists) {
            db.execSQL("ALTER TABLE applications ADD COLUMN application_status TEXT DEFAULT 'Pending'");
        }
    }

//new





    public boolean registerUser(String name, String email, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        // Current date in yyyy-MM-dd format
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        values.put("name", name);
        values.put("email", email);
        values.put("password", password);
        values.put("role", role);
        values.put("status", "active"); // 🆕
        values.put("registration_date", currentDate); // 🆕
        long result = db.insert("users", null, values);
        return result != -1;
    }

    public Cursor loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM users WHERE email=? AND password=?", new String[]{email, password});
    }


    // Insert new profile
    // Insert new profile

    // Insert profile
    public boolean insertProfile(JobseekerProfile profile) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("firstName", profile.firstName != null ? profile.firstName.trim() : null);
        cv.put("lastName", profile.lastName != null ? profile.lastName.trim() : null);
        cv.put("dob", profile.dob != null ? profile.dob.trim() : null);
        cv.put("gender", profile.gender != null ? profile.gender.trim() : null);
        cv.put("email", profile.email != null ? profile.email.trim() : null);
        cv.put("phone", profile.phone != null ? profile.phone.trim() : null);
        cv.put("address", profile.address != null ? profile.address.trim() : null);
        cv.put("currentPosition", profile.currentPosition != null ? profile.currentPosition.trim() : null);
        cv.put("academicQualification", profile.academicQualification != null ? profile.academicQualification.trim() : null);
        cv.put("photoPath", profile.photoPath != null ? profile.photoPath.trim() : null);

        long result = -1;
        try {
            result = db.insert("profile", null, cv);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.close();
        }
        return result != -1;
    }

    // Get profile by email
    public JobseekerProfile getProfileByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        JobseekerProfile p = null;

        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM profile WHERE email = ?", new String[]{email});
            if (cursor.moveToFirst()) {
                p = new JobseekerProfile();
                p.id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                p.firstName = cursor.getString(cursor.getColumnIndexOrThrow("firstName"));
                p.lastName = cursor.getString(cursor.getColumnIndexOrThrow("lastName"));
                p.dob = cursor.getString(cursor.getColumnIndexOrThrow("dob"));
                p.gender = cursor.getString(cursor.getColumnIndexOrThrow("gender"));
                p.email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                p.phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
                p.address = cursor.getString(cursor.getColumnIndexOrThrow("address"));
                p.currentPosition = cursor.getString(cursor.getColumnIndexOrThrow("currentPosition"));
                p.academicQualification = cursor.getString(cursor.getColumnIndexOrThrow("academicQualification"));
                p.photoPath = cursor.getString(cursor.getColumnIndexOrThrow("photoPath"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return p;
    }

    // Update profile by email
    public boolean updateProfile(JobseekerProfile profile) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("firstName", profile.firstName != null ? profile.firstName.trim() : null);
        cv.put("lastName", profile.lastName != null ? profile.lastName.trim() : null);
        cv.put("dob", profile.dob != null ? profile.dob.trim() : null);
        cv.put("gender", profile.gender != null ? profile.gender.trim() : null);
        cv.put("phone", profile.phone != null ? profile.phone.trim() : null);
        cv.put("address", profile.address != null ? profile.address.trim() : null);
        cv.put("currentPosition", profile.currentPosition != null ? profile.currentPosition.trim() : null);
        cv.put("academicQualification", profile.academicQualification != null ? profile.academicQualification.trim() : null);
        cv.put("photoPath", profile.photoPath != null ? profile.photoPath.trim() : null);

        int updated = 0;
        try {
            updated = db.update("profile", cv, "email=?", new String[]{profile.email.trim()});
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.close();
        }
        return updated > 0;
    }

    // Delete profile by email
    public boolean deleteProfile(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        int deleted = 0;
        try {
            deleted = db.delete("profile", "email=?", new String[]{email.trim()});
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.close();
        }
        return deleted > 0;
    }
    // Insert job post
    public boolean insertJob(String title, String description, String company, String location, String postedBy,   String category, String education, String salary, String skills, String experience, String deadline) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        cv.put("description", description);
        cv.put("company", company);
        cv.put("location", location);
        cv.put("postedBy", postedBy);
        cv.put("category", category);
        cv.put("education", education);
        cv.put("salary", salary);
        cv.put("skills", skills);
        cv.put("experience", experience);
        cv.put("deadline", deadline);
        long result = db.insert("job_posts", null, cv);
        return result != -1;
    }

    // Get all jobs
    public Cursor getAllJobs() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM job_posts", null);
    }

    // Apply for job
    public boolean applyForJob(int jobId, String email, String coverLetter, String cvPath) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Check if already applied
        Cursor cursor = db.rawQuery("SELECT * FROM applications WHERE jobId = ? AND jobseekerEmail = ?", new String[]{String.valueOf(jobId), email});
        if (cursor.moveToFirst()) {
            cursor.close();
            return false; // Already applied
        }
        cursor.close();

        ContentValues cv = new ContentValues();
        cv.put("jobId", jobId);
        cv.put("jobseekerEmail", email);
        cv.put("application_status", "Pending");
        cv.put("coverLetter", coverLetter);
        cv.put("cvPath", cvPath);

        long result = db.insert("applications", null, cv);
        return result != -1;
    }


    // Get applicants for a job
    public Cursor getApplicantsForJob(int jobId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT jobseekerEmail, application_status, coverLetter, cvPath FROM applications WHERE jobId = ?",
                new String[]{String.valueOf(jobId)}
        );
    }
    // ✅ Get applicants by recruiter email

    public Cursor getApplicantsByRecruiterEmail(String recruiterEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT a.jobseekerEmail, a.application_status, a.coverLetter, " +
                        "a.name, a.motherName, a.fatherName, a.phone, a.presentAddress, a.permanentAddress, " +
                        "a.education, a.skill, a.experience, a.currentPosition, a.projectUrl " +
                        "FROM applications a " +
                        "JOIN job_posts j ON a.jobId = j.id " +
                        "WHERE j.postedBy = ?",
                new String[]{recruiterEmail}
        );
    }

    public Cursor getApplicantsByFilters(String recruiterEmail, String statusFilter, String addressFilter, String skillFilter, String experienceFilter, String keyword) {
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder query = new StringBuilder();
        ArrayList<String> argsList = new ArrayList<>();

        query.append("SELECT a.jobseekerEmail, a.application_status, a.coverLetter, ")
                .append("a.name, a.motherName, a.fatherName, a.phone, a.presentAddress, a.permanentAddress, ")
                .append("a.education, a.skill, a.experience, a.currentPosition, a.projectUrl ")
                .append("FROM applications a ")
                .append("JOIN job_posts j ON a.jobId = j.id ")
                .append("WHERE j.postedBy = ? ");
        argsList.add(recruiterEmail);

        // Status filter
        if (statusFilter != null && !statusFilter.isEmpty()) {
            query.append("AND a.application_status = ? ");
            argsList.add(statusFilter);
        }

        // Address filter (check in presentAddress OR permanentAddress)
        if (addressFilter != null && !addressFilter.isEmpty()) {
            query.append("AND (a.presentAddress LIKE ? OR a.permanentAddress LIKE ?) ");
            argsList.add("%" + addressFilter + "%");
            argsList.add("%" + addressFilter + "%");
        }

        // Skill filter
        if (skillFilter != null && !skillFilter.isEmpty()) {
            query.append("AND a.skill LIKE ? ");
            argsList.add("%" + skillFilter + "%");
        }

        // Experience filter
        if (experienceFilter != null && !experienceFilter.isEmpty()) {
            query.append("AND a.experience LIKE ? ");
            argsList.add("%" + experienceFilter + "%");
        }

        // Keyword filter (search email, name, coverLetter)
        if (keyword != null && !keyword.isEmpty()) {
            query.append("AND (a.jobseekerEmail LIKE ? OR a.name LIKE ? OR a.coverLetter LIKE ?) ");
            argsList.add("%" + keyword + "%");
            argsList.add("%" + keyword + "%");
            argsList.add("%" + keyword + "%");
        }

        return db.rawQuery(query.toString(), argsList.toArray(new String[0]));
    }

//myapplication search

    public Cursor getApplicationsFiltered(String jobseekerEmail, String title, String keyword, String status) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<String> args = new ArrayList<>();
        StringBuilder query = new StringBuilder(
                "SELECT job_posts.id, job_posts.title, job_posts.company, job_posts.location, job_posts.description, " +
                        "job_posts.category, job_posts.education, job_posts.salary, job_posts.skills, job_posts.experience, job_posts.deadline, " +
                        "applications.application_status, applications.coverLetter, applications.cvPath, " +
                        "applications.objective, applications.name, applications.motherName, applications.fatherName, applications.phone, " +
                        "applications.presentAddress, applications.permanentAddress, applications.education, applications.skill, " +
                        "applications.experience, applications.currentPosition, applications.projectUrl " +
                        "FROM applications INNER JOIN job_posts ON applications.jobId = job_posts.id " +
                        "WHERE applications.jobseekerEmail = ? ");
        args.add(jobseekerEmail);

        if (title != null && !title.isEmpty()) {
            query.append("AND job_posts.title LIKE ? ");
            args.add("%" + title + "%");
        }

        if (keyword != null && !keyword.isEmpty()) {
            query.append("AND (job_posts.company LIKE ? OR job_posts.location LIKE ? OR job_posts.salary LIKE ?) ");
            String kw = "%" + keyword + "%";
            args.add(kw);
            args.add(kw);
            args.add(kw);
        }

        if (status != null && !status.isEmpty()) {
            query.append("AND applications.application_status = ? ");
            args.add(status);
        }

        return db.rawQuery(query.toString(), args.toArray(new String[0]));
    }





    // ✅ Update application status by jobseeker email
    public boolean updateApplicationStatusByEmail(String jobseekerEmail, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("application_status", newStatus);

        int rows = db.update("applications", values, "jobseekerEmail = ?", new String[]{jobseekerEmail});
        return rows > 0;
    }



    // Update application status by applicant email and jobId
    public boolean updateApplicationStatus(int jobId, String jobseekerEmail, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("application_status", newStatus);
        int updated = db.update("applications", cv, "jobId=? AND jobseekerEmail=?", new String[]{String.valueOf(jobId), jobseekerEmail});
        return updated > 0;
    }

    public JobPost getJobPostById(int jobId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM job_posts WHERE id = ?", new String[]{String.valueOf(jobId)});
        if (cursor.moveToFirst()) {

            JobPost job = new JobPost(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    cursor.getString(cursor.getColumnIndexOrThrow("company")),
                    cursor.getString(cursor.getColumnIndexOrThrow("location")),
                    cursor.getString(cursor.getColumnIndexOrThrow("category")),
                    cursor.getString(cursor.getColumnIndexOrThrow("education")),
                    cursor.getString(cursor.getColumnIndexOrThrow("salary")),
                    cursor.getString(cursor.getColumnIndexOrThrow("skills")),
                    cursor.getString(cursor.getColumnIndexOrThrow("experience")),
                    cursor.getString(cursor.getColumnIndexOrThrow("deadline")),
                    cursor.getString(cursor.getColumnIndexOrThrow("postedBy"))
            );
            cursor.close();
            return job;
        }
        cursor.close();
        return null;
    }






    public Cursor getApplicationsByJobseeker(String jobseekerEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT job_posts.id, job_posts.title, job_posts.company, job_posts.location, job_posts.description, " +
                        "job_posts.category, job_posts.education, job_posts.salary, job_posts.skills, job_posts.experience, job_posts.deadline, " +
                        "applications.application_status, applications.coverLetter, applications.cvPath, " +
                        "applications.objective, applications.name, applications.motherName, applications.fatherName, applications.phone, " +
                        "applications.presentAddress, applications.permanentAddress, applications.education, applications.skill, " +
                        "applications.experience, applications.currentPosition, applications.projectUrl " +
                        "FROM applications INNER JOIN job_posts ON applications.jobId = job_posts.id " +
                        "WHERE applications.jobseekerEmail = ?",
                new String[]{jobseekerEmail});
    }






    public Cursor getJobsPostedBy(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM job_posts WHERE postedBy = ?", new String[]{email});
    }
    // deadline pass hole auto remove
    public int deleteExpiredJobs(String currentDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("job_posts", "deadline < ?", new String[]{currentDate});
    }
    public int getLastPostedJobId(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM job_posts WHERE postedBy = ? ORDER BY id DESC LIMIT 1", new String[]{email});
        if (cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            cursor.close();
            return id;
        }
        cursor.close();
        return -1;
    }






    // Save job to wishlist
    public boolean saveJobToWishlist(int jobId, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM wishlist WHERE jobId = ? AND jobseekerEmail = ?", new String[]{String.valueOf(jobId), email});
        if (cursor.moveToFirst()) {
            cursor.close();
            return false; // Already saved
        }
        cursor.close();

        ContentValues cv = new ContentValues();
        cv.put("jobId", jobId);
        cv.put("jobseekerEmail", email);
        long result = db.insert("wishlist", null, cv);
        return result != -1;
    }

    // Get saved jobs
    public Cursor getSavedJobs(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT job_posts.* FROM job_posts INNER JOIN wishlist ON job_posts.id = wishlist.jobId WHERE wishlist.jobseekerEmail = ?", new String[]{email});

}

    // New Application Model (CV-free)
    public boolean applyWithDetails(int jobId, String email, String coverLetter, String objective,
                                    String name, String motherName, String fatherName, String phone,
                                    String presentAddress, String permanentAddress,
                                    String education, String skill, String experience,
                                    String currentPosition, String projectUrl) {

        SQLiteDatabase db = this.getWritableDatabase();

        // Prevent duplicate
        Cursor cursor = db.rawQuery("SELECT * FROM applications WHERE jobId=? AND jobseekerEmail=?", new String[]{String.valueOf(jobId), email});
        if (cursor.moveToFirst()) {
            cursor.close();
            return false; // Already applied
        }
        cursor.close();

        ContentValues cv = new ContentValues();
        cv.put("jobId", jobId);
        cv.put("jobseekerEmail", email);
        cv.put("application_status", "Pending");
        cv.put("coverLetter", coverLetter);
        cv.put("cvPath", "N/A");  // not used anymore

        // Additional fields
        cv.put("objective", objective);
        cv.put("name", name);
        cv.put("motherName", motherName);
        cv.put("fatherName", fatherName);
        cv.put("phone", phone);
        cv.put("presentAddress", presentAddress);
        cv.put("permanentAddress", permanentAddress);
        cv.put("education", education);
        cv.put("skill", skill);
        cv.put("experience", experience);
        cv.put("currentPosition", currentPosition);
        cv.put("projectUrl", projectUrl);

        long result = db.insert("applications", null, cv);
        return result != -1;
    }




    public Cursor getAppliedJobsByUser(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT job_posts.* FROM job_posts " +
                        "INNER JOIN applications ON job_posts.id = applications.jobId " +
                        "WHERE applications.jobseekerEmail = ?",
                new String[]{email}
        );
    }

    //for admin
    // Get all users
    public Cursor getAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM users", null);
    }

    // Get users with filters (role/status)
    public Cursor getUsersByFilter(String role, String keyword, int limit, int offset) {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<String> args = new ArrayList<>();
        StringBuilder query = new StringBuilder("SELECT * FROM users WHERE 1=1 ");

        if (role != null && !role.isEmpty()) {
            query.append("AND role = ? ");
            args.add(role);
        }

        if (keyword != null && !keyword.isEmpty()) {
            query.append("AND (LOWER(name) LIKE LOWER(?) OR LOWER(email) LIKE LOWER(?)) ");
            args.add("%" + keyword.toLowerCase() + "%");
            args.add("%" + keyword.toLowerCase() + "%");
        }

        query.append(" ORDER BY registration_date DESC LIMIT ? OFFSET ?");
        args.add(String.valueOf(limit));
        args.add(String.valueOf(offset));

        return db.rawQuery(query.toString(), args.toArray(new String[0]));
    }

    // Delete user
    public boolean deleteUserByEmail(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete("users", "email=?", new String[]{email});
        return rows > 0;
    }

    // Count users by status/role
    // Example: safer countUsers method with null check
    public int countUsers(String role) {
        SQLiteDatabase db = this.getReadableDatabase();
        int count = 0;
        Cursor cursor = null;

        try {
            if (role == null || role.isEmpty()) {
                cursor = db.rawQuery("SELECT COUNT(*) FROM users", null);
            } else {
                cursor = db.rawQuery("SELECT COUNT(*) FROM users WHERE role = ?", new String[]{role});
            }
            if (cursor.moveToFirst()) count = cursor.getInt(0);
        } finally {
            if (cursor != null) cursor.close();
        }

        return count;
    }

    public Cursor getNewUsers(String sinceDate) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM users WHERE registration_date >= ?", new String[]{sinceDate});
    }
    public boolean updateUserStatus(String email, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", newStatus);
        int rows = db.update("users", values, "email=?", new String[]{email});
        return rows > 0;
    }


    public Map<String, Integer> getMonthlyUserRegistrations() {
        Map<String, Integer> result = new LinkedHashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT substr(registration_date, 1, 7) AS month, COUNT(*) AS total " +
                "FROM users GROUP BY month ORDER BY month DESC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                String month = cursor.getString(cursor.getColumnIndexOrThrow("month"));
                int count = cursor.getInt(cursor.getColumnIndexOrThrow("total"));
                result.put(month, count);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return result;
    }

    public int getActiveUserCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) AS total FROM users WHERE status = ?";
        Cursor cursor = db.rawQuery(query, new String[]{"active"});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(cursor.getColumnIndexOrThrow("total"));
        }
        cursor.close();
        return count;
    }

    //admin company er jonno
    public List<Company> getAllCompany() {
        List<Company> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM companies", null);

        if (cursor.moveToFirst()) {
            do {
                Company c = new Company();
                c.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
                c.setCompanyName(cursor.getString(cursor.getColumnIndexOrThrow("companyName")));
                c.setPhone(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
                c.setWebsite(cursor.getString(cursor.getColumnIndexOrThrow("website")));
                c.setIndustry(cursor.getString(cursor.getColumnIndexOrThrow("industry")));
                c.setCompanySize(cursor.getString(cursor.getColumnIndexOrThrow("companySize")));
                c.setEstablishedYear(cursor.getString(cursor.getColumnIndexOrThrow("establishedYear")));
                c.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));
                c.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                c.setLinkedIn(cursor.getString(cursor.getColumnIndexOrThrow("linkedIn")));
                c.setFacebook(cursor.getString(cursor.getColumnIndexOrThrow("facebook")));
                c.setRegistrationNumber(cursor.getString(cursor.getColumnIndexOrThrow("registrationNumber")));
                c.setRating(getAverageRating(c.getEmail()));
                c.setRatingCount(getRatingCount(c.getEmail()));

                int blockedInt = cursor.getInt(cursor.getColumnIndexOrThrow("isBlocked"));
                c.setBlocked(blockedInt == 1);

                list.add(c);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }


    public String getCompanyImage(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT imageUri FROM company_profile WHERE email = ?", new String[]{email});
        String imageUri = null;
        if (cursor.moveToFirst()) {
            imageUri = cursor.getString(cursor.getColumnIndexOrThrow("imageUri"));
        }
        cursor.close();
        return imageUri;
    }
    public boolean setCompanyBlocked(String email, boolean isBlocked) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("isBlocked", isBlocked ? 1 : 0);
        return db.update("companies", values, "email=?", new String[]{email}) > 0;
    }
    public int getRatingCount(String companyEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) as count FROM company_ratings WHERE company_email = ?", new String[]{companyEmail});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(cursor.getColumnIndexOrThrow("count"));
        }
        cursor.close();
        return count;
    }


        public Map<String, Integer> getJobPostCountByCategory() {
        Map<String, Integer> result = new LinkedHashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT category, COUNT(*) AS total FROM job_posts GROUP BY category";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                int count = cursor.getInt(cursor.getColumnIndexOrThrow("total"));
                result.put(category, count);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return result;
    }


    public Map<String, Integer> getApplicationStatusSummary() {
        Map<String, Integer> result = new LinkedHashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT application_status, COUNT(*) AS total FROM applications GROUP BY application_status";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                String status = cursor.getString(cursor.getColumnIndexOrThrow("application_status"));
                int count = cursor.getInt(cursor.getColumnIndexOrThrow("total"));
                result.put(status, count);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return result;
    }
    public List<String> getCompanyRatingsSummary() {
        List<String> result = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT company_email, AVG(rating) AS avg_rating, COUNT(*) AS total_ratings " +
                "FROM company_ratings GROUP BY company_email";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                String email = cursor.getString(cursor.getColumnIndexOrThrow("company_email"));
                float avgRating = cursor.getFloat(cursor.getColumnIndexOrThrow("avg_rating"));
                int total = cursor.getInt(cursor.getColumnIndexOrThrow("total_ratings"));
                result.add(email + " — ⭐ " + avgRating + " (" + total + " votes)");
            } while (cursor.moveToNext());
        }
        cursor.close();
        return result;
    }

    public int getTotalJobPostCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) AS total FROM job_posts", null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(cursor.getColumnIndexOrThrow("total"));
        }
        cursor.close();
        return count;
    }
    public int getMonthlyApplicationCount() {
        SQLiteDatabase db = this.getReadableDatabase();  // add this line!
        int count = 0;
        String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());

        String query = "SELECT COUNT(*) FROM applications WHERE strftime('%Y-%m', applied_date) = ?";
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(query, new String[]{currentMonth});
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();  // close database after use
        }
        return count;
    }



    public Map<String, Integer> getCompanyWiseJobCount() {
        Map<String, Integer> result = new LinkedHashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT company, COUNT(*) AS total FROM job_posts GROUP BY company";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                String company = cursor.getString(cursor.getColumnIndexOrThrow("company"));
                int count = cursor.getInt(cursor.getColumnIndexOrThrow("total"));
                result.put(company, count);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close(); // Good practice to close the DB if you're done
        return result;
    }



}
