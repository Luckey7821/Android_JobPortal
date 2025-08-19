package com.example.job_portal.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.job_portal.R;
import com.example.job_portal.model.Company;

import java.util.ArrayList;
import java.util.List;

public class CompaniesAdapter extends RecyclerView.Adapter<CompaniesAdapter.ViewHolder> {

    public interface OnCompanyActionListener {
        void onViewClicked(Company company);
        void onBlockClicked(Company company);
        void onDeleteClicked(Company company);
    }

    private Context context;
    private List<Company> companies;
    private OnCompanyActionListener actionListener;

    public CompaniesAdapter(Context context, List<Company> companies, OnCompanyActionListener listener) {
        this.context = context;
        this.companies = companies != null ? companies : new ArrayList<>();
        this.actionListener = listener;
    }

    public void updateList(List<Company> newList) {
        companies.clear();
        companies.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CompaniesAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_company, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CompaniesAdapter.ViewHolder holder, int position) {
        Company company = companies.get(position);

        holder.tvCompanyName.setText(company.getCompanyName());
        holder.tvIndustry.setText(company.getIndustry());
        holder.tvRating.setText("Rating: " + company.getRating() + " (" + company.getRatingCount() + ")");
        holder.tvStatus.setText(company.isBlocked() ? "Status: Blocked" : "Status: Active");
        holder.tvStatus.setTextColor(company.isBlocked() ? 0xFFD32F2F : 0xFF00796B);

        holder.btnBlock.setText(company.isBlocked() ? "Unblock" : "Block");

        holder.btnView.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onViewClicked(company);
        });

        holder.btnBlock.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onBlockClicked(company);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onDeleteClicked(company);
        });
    }

    @Override
    public int getItemCount() {
        return companies.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvCompanyName, tvIndustry, tvRating, tvStatus;
        Button btnView, btnBlock, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCompanyName = itemView.findViewById(R.id.tvCompanyName);
            tvIndustry = itemView.findViewById(R.id.tvIndustry);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnView = itemView.findViewById(R.id.btnView);
            btnBlock = itemView.findViewById(R.id.btnBlock);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
