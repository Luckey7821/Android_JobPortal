package com.example.job_portal.adapter;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.example.job_portal.R;
import com.example.job_portal.activities.ApplyActivity;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.JobPost;

import java.util.List;
public class JobPostAdapter extends RecyclerView.Adapter<JobPostAdapter.JobViewHolder>{
    private Context context;
    private List<JobPost> jobList;
    private SQLiteHelper dbHelper;
    private String jobseekerEmail;

    public JobPostAdapter(Context context, List<JobPost> jobList, String jobseekerEmail) {
        this.context = context;
        this.jobList = jobList;
        this.jobseekerEmail = jobseekerEmail;
        this.dbHelper = new SQLiteHelper(context);
    }

    @Override
    public JobViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_job_post, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(JobViewHolder holder, int position) {
        JobPost job = jobList.get(position);

        holder.tvTitle.setText("📌 " + job.title);
        holder.tvCompany.setText("🏢 " + "Company Name:" + job.company);
        holder.tvLocation.setText("📍 " + "Location:" +  job.location);
        holder.tvDescription.setText("📝 " + job.description);
        holder.tvCategory.setText("🗂️ Category: " + job.category);
        holder.tvEducation.setText("🎓 Education: " + job.education);
        holder.tvSalary.setText("💰 Salary: " + job.salary);
        holder.tvSkills.setText("🛠️ Skills: " + job.skills);
        holder.tvExperience.setText("⌛ Experience: " + job.experience);
        holder.tvDeadline.setText("🕒 Deadline: " + job.deadline);


        holder.btnApply.setOnClickListener(v -> {
            Intent intent = new Intent(context, ApplyActivity.class);
            intent.putExtra("jobId", job.id);
            intent.putExtra("jobTitle", job.title);
            intent.putExtra("jobseekerEmail", jobseekerEmail);
            context.startActivity(intent);
        });


//        holder.btnApply.setOnClickListener(v -> {
//            boolean applied = dbHelper.applyForJob(job.id, jobseekerEmail);
//            if (applied) {
//                Toast.makeText(context, "✅ Applied successfully!", Toast.LENGTH_SHORT).show();
//            } else {
//                Toast.makeText(context, "⚠️ You already applied for this job.", Toast.LENGTH_SHORT).show();
//            }
//        });

        holder.btnSave.setOnClickListener(v -> {
            boolean saved = dbHelper.saveJobToWishlist(job.id, jobseekerEmail);
            if (saved) {
                Toast.makeText(context, "❤️ Job saved to wishlist!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "⚠️ Job already in wishlist.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    public static class JobViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCompany, tvLocation, tvDescription;
        TextView tvCategory, tvEducation, tvSalary, tvSkills, tvExperience, tvDeadline;
        Button btnApply, btnSave;

        public JobViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCompany = itemView.findViewById(R.id.tvCompany);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvEducation = itemView.findViewById(R.id.tvEducation);
            tvSalary = itemView.findViewById(R.id.tvSalary);
            tvSkills = itemView.findViewById(R.id.tvSkills);
            tvExperience = itemView.findViewById(R.id.tvExperience);
            tvDeadline = itemView.findViewById(R.id.tvDeadline);
            btnApply = itemView.findViewById(R.id.btnApply);
            btnSave = itemView.findViewById(R.id.btnSave);
        }
    }

}
