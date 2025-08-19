package com.example.job_portal.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.job_portal.R;
import com.example.job_portal.model.JobPost;

import java.util.ArrayList;
import java.util.List;
public class RecentJobPostsAdapter extends RecyclerView.Adapter<RecentJobPostsAdapter.ViewHolder>{
    private List<JobPost> jobList = new ArrayList<>();

    public void setJobList(List<JobPost> jobs) {
        this.jobList = jobs;
        notifyDataSetChanged();
    }

    @Override
    public RecentJobPostsAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recent_job_post, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(RecentJobPostsAdapter.ViewHolder holder, int position) {
        JobPost job = jobList.get(position);
        holder.tvJobTitle.setText(job.title);
        holder.tvCompanyName.setText(job.company);
        holder.tvLocation.setText(job.location);
        holder.tvCategory.setText(job.category);
        holder.tvDeadline.setText("Deadline: " + job.deadline);
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvJobTitle, tvCompanyName, tvLocation, tvCategory, tvDeadline;

        public ViewHolder(View itemView) {
            super(itemView);
            tvJobTitle = itemView.findViewById(R.id.tvJobTitle);
            tvCompanyName = itemView.findViewById(R.id.tvCompanyName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDeadline = itemView.findViewById(R.id.tvDeadline);
        }
    }


}
