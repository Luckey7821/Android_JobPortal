package com.example.job_portal.adapter;
import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import java.io.File;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.FileProvider;

import com.example.job_portal.R;
import com.example.job_portal.model.JobApplication;

import java.util.ArrayList;
import com.example.job_portal.R;
import com.example.job_portal.model.JobPost;

import java.util.ArrayList;
public class MyApplicationsAdapter extends BaseAdapter {

    Context context;
    ArrayList<JobApplication> list;
    LayoutInflater inflater;

    public MyApplicationsAdapter(Context context, ArrayList<JobApplication> list) {
        this.context = context;
        this.list = list;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() { return list.size(); }

    @Override
    public Object getItem(int position) { return list.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    @SuppressLint("ViewHolder")
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = inflater.inflate(R.layout.list_item_my_application, parent, false);

        TextView tvJobId = view.findViewById(R.id.tvJobId);
        TextView tvJobTitle = view.findViewById(R.id.tvJobTitle);
        TextView tvCoverLetter = view.findViewById(R.id.tvCoverLetter);
        TextView tvStatus = view.findViewById(R.id.tvStatus);

        Button btnViewPersonal = view.findViewById(R.id.btnPersonal);
        Button btnViewDetails = view.findViewById(R.id.btnDetails);
       // Button btnStatus = view.findViewById(R.id.btnStatus);


        JobApplication job = list.get(position);

        tvJobId.setText("Job ID: " + job.jobId);
        tvJobTitle.setText("Title: " + job.title);
        tvCoverLetter.setText("Cover Letter: " + job.coverLetter);
        tvStatus.setText("Status: " + job.status);


        btnViewDetails.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("📄 Job Details")
                    .setMessage(
                            "🆔 ID: " + job.jobId + "\n\n" +
                                    "📌 Title: " + job.title + "\n\n" +
                                    "🏢 Company: " + job.company + "\n\n" +
                                    "📍 Location: " + job.location + "\n\n" +
                                    "📝 Description: " + job.description
                                    + "\n\n" +
                                    "🗂️ Category: " + job.category + "\n\n" +
                                    "🎓 Education: " + job.education + "\n\n" +
                                    "💰 Salary: " + job.salary + "\n\n" +
                                    "🛠️ Skills: " + job.skills + "\n\n" +
                                    "⌛ Experience: " + job.experience + "\n\n" +
                                    "🕒 Deadline: " + job.deadline
                    )
                    .setPositiveButton("Close", null)
                    .show();
        });

        // Personal Details
        btnViewPersonal.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("👤 Personal Details")
                    .setMessage(

                            "🧑‍💼 Name: *" + job.name + "*\n\n" +
                                    "👩 Mother's Name: *" + job.motherName + "*\n\n" +
                                    "👨 Father's Name: *" + job.fatherName + "*\n\n" +
                                    "📞 Phone: *" + job.phone + "*\n\n" +
                                    "🏠 Present Address: *" + job.presentAddress + "*\n\n" +
                                    "📬 Permanent Address: *" + job.permanentAddress + "*\n\n" +
                                    "🎓 Education: *" + job.educationBackground + "*\n\n" +
                                    "🛠️ Skill: *" + job.skill + "*\n\n" +
                                    "💼 Experience: *" + job.workExperience + "*\n\n" +
                                    "📌 Current Position: *" + job.currentPosition + "*\n\n" +
                                    "🌐 Project URL: *" + job.projectUrl + "*"

                    )
                    .setPositiveButton("Close", null)
                    .show();
        });

        return view;
    }

}