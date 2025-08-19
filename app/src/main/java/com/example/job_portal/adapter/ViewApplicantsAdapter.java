package com.example.job_portal.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;

import com.example.job_portal.R;
//import com.example.job_portal.activities.ViewApplicantsActivity;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.Applicant;
import com.example.job_portal.model.JobPost;

import java.io.File;
import java.util.ArrayList;

public class ViewApplicantsAdapter extends BaseAdapter {

    private final Context context;
    private final ArrayList<Applicant> applicants;
    //private final int jobId;
    private final SQLiteHelper dbHelper;

    public ViewApplicantsAdapter(Context context, ArrayList<Applicant> applicants,  SQLiteHelper dbHelper) {
        this.context = context;
        this.applicants = applicants;
        this.dbHelper = dbHelper;
    }




    @Override
    public int getCount() {
        return applicants.size();
    }

    @Override
    public Object getItem(int position) {
        return applicants.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null)
            view = LayoutInflater.from(context).inflate(R.layout.item_applicant, parent, false);

        TextView tvEmail = view.findViewById(R.id.tvEmail);
        TextView tvStatus = view.findViewById(R.id.tvStatus);
        TextView tvCoverLetter = view.findViewById(R.id.tvCoverLetter);

        Button btnAccept = view.findViewById(R.id.btnAccept);
        Button btnReject = view.findViewById(R.id.btnReject);
        Button btnShortlist = view.findViewById(R.id.btnShortlist);
        Button btnViewDetails = view.findViewById(R.id.btnViewDetails);

        Applicant applicant = applicants.get(position);

        tvEmail.setText("Email: " + applicant.email);
        tvStatus.setText("Status: " + applicant.status);
        tvCoverLetter.setText("Cover Letter: " + applicant.coverLetter);

        // Disable buttons if already set
        if (applicant.status.equalsIgnoreCase("Accepted")) {
            btnAccept.setEnabled(false);
            btnAccept.setAlpha(0.5f);
        } else {
            btnAccept.setEnabled(true);
            btnAccept.setAlpha(1f);
        }

        if (applicant.status.equalsIgnoreCase("Rejected")) {
            btnReject.setEnabled(false);
            btnReject.setAlpha(0.5f);
        } else {
            btnReject.setEnabled(true);
            btnReject.setAlpha(1f);
        }

        if (applicant.status.equalsIgnoreCase("Shortlisted")) {
            btnShortlist.setEnabled(false);
            btnShortlist.setAlpha(0.5f);
        } else {
            btnShortlist.setEnabled(true);
            btnShortlist.setAlpha(1f);
        }

        btnAccept.setOnClickListener(v -> updateStatus(applicant.email, "Accepted", position));
        btnReject.setOnClickListener(v -> updateStatus(applicant.email, "Rejected", position));
        btnShortlist.setOnClickListener(v -> updateStatus(applicant.email, "Shortlisted", position));

        btnViewDetails.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Applicant Details")
                    .setMessage(
                            "Email: " + applicant.email + "\n\n" +
                                    "Status: " + applicant.status + "\n\n" +
                                    "Cover Letter:\n" + applicant.coverLetter
                                    + "\n\n" +

                                    "🧑‍💼 Name: " + applicant.name + "\n" +
                                    "👩 Mother's Name: " + applicant.motherName + "\n" +
                                    "👨 Father's Name: " + applicant.fatherName + "\n" +
                                    "📞 Phone: " + applicant.phone + "\n" +
                                    "🏠 Present Address: " + applicant.presentAddress + "\n" +
                                    "📬 Permanent Address: " + applicant.permanentAddress + "\n" +
                                    "🎓 Education: " + applicant.educationBackground + "\n" +
                                    "🛠️ Skill: " + applicant.skill + "\n" +
                                    "💼 Experience: " + applicant.workExperience + "\n" +
                                    "📌 Current Position: " + applicant.currentPosition + "\n" +
                                    "🌐 Project URL: " + applicant.projectUrl
                    )
                    .setPositiveButton("Close", null)
                    .show();
        });

        return view;
    }

    private void updateStatus(String email, String newStatus, int position) {
        boolean success = dbHelper.updateApplicationStatusByEmail(email, newStatus);
        if (success) {
            Toast.makeText(context, "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
            applicants.get(position).status = newStatus;
            notifyDataSetChanged();
        } else {
            Toast.makeText(context, "Failed to update status", Toast.LENGTH_SHORT).show();
        }
    }





}


