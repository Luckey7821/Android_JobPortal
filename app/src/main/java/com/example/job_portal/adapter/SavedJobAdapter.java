package com.example.job_portal.adapter;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.JobPost;

import java.util.List;

public class SavedJobAdapter extends RecyclerView.Adapter<SavedJobAdapter.JobViewHolder>{
    private Context context;
    private List<JobPost> jobList;
    private SQLiteHelper dbHelper;

    public SavedJobAdapter(Context context, List<JobPost> jobList) {
        this.context = context;
        this.jobList = jobList;
        this.dbHelper = new SQLiteHelper(context);
    }

    @Override
    public JobViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_saved_job, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(JobViewHolder holder, int position) {
        JobPost job = jobList.get(position);

        holder.tvTitle.setText(job.title);
        holder.tvCompany.setText("🏢 Company Name " + job.company);
        holder.tvLocation.setText("📍 Location" + job.location);
      //  holder.tvDescription.setText("📝Description " + job.description);
       // holder.tvCategory.setText("📂 Category: " + job.category);
       // holder.tvEducation.setText("🎓 Education: " + job.education);
        holder.tvSalary.setText("💰 Salary: " + job.salary);
      //  holder.tvSkills.setText("🛠️ Skills: " + job.skills);
      //  holder.tvExperience.setText("🕒 Experience: " + job.experience);
        holder.tvDeadline.setText("📅 Deadline: " + job.deadline);



        holder.btnDetails.setOnClickListener(v -> {
            String message = "📝 Description: " + job.description +
                    "\n🏢 Company: " + job.company +
                    "\n📍 Location: " + job.location +
                    "\n📂 Category: " + job.category +
                    "\n🎓 Education: " + job.education +
                    "\n💰 Salary: " + job.salary +
                    "\n🛠️ Skills: " + job.skills +
                    "\n🕒 Experience: " + job.experience +
                    "\n📅 Deadline: " + job.deadline;

            new AlertDialog.Builder(context)
                    .setTitle(job.title)
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .show();
        });




        holder.btnRemove.setOnClickListener(v -> {
            dbHelper.getWritableDatabase().delete("wishlist", "jobId=?", new String[]{String.valueOf(job.id)});
            jobList.remove(position);
            notifyItemRemoved(position);
            Toast.makeText(context, "❌ Job removed from wishlist", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    public static class JobViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCompany, tvLocation, tvDescription;;
        TextView tvCategory, tvEducation, tvSalary, tvSkills, tvExperience, tvDeadline;
        Button btnDetails, btnRemove;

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
            btnDetails = itemView.findViewById(R.id.btnDetails);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}
