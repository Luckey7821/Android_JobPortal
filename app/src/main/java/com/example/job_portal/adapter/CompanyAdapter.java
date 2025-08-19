package com.example.job_portal.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.Company;

import java.util.List;

public class CompanyAdapter extends RecyclerView.Adapter<CompanyAdapter.CompanyViewHolder> {
    private Context context;
    private List<Company> companyList;
    private OnCompanyActionListener listener;

    // Interface for button actions
    public interface OnCompanyActionListener {
        void onView(Company company);
        void onDelete(Company company);
        void onBlockToggle(Company company, boolean block);
    }

    public CompanyAdapter(Context context, List<Company> companyList, OnCompanyActionListener listener) {
        this.context = context;
        this.companyList = companyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CompanyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_company, parent, false);
        return new CompanyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CompanyViewHolder holder, int position) {
        Company company = companyList.get(position);

        holder.tvName.setText(company.getCompanyName());
        holder.tvIndustry.setText(company.getIndustry());
        holder.tvRating.setText("Rating: " + String.format("%.1f", company.getRating()) + " (" + company.getRatingCount() + ")");
        holder.tvStatus.setText("Status: " + (company.isBlocked() ? "Blocked" : "Active"));
        holder.btnBlock.setText(company.isBlocked() ? "Unblock" : "Block");

        // ✅ Load image from DB (no fallback image)
        String imageUri = new SQLiteHelper(context).getCompanyImage(company.getEmail());
        if (imageUri != null && !imageUri.isEmpty()) {
            holder.imgCompany.setImageURI(Uri.parse(imageUri));
        }

        holder.btnView.setOnClickListener(v -> listener.onView(company));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(company));
        holder.btnBlock.setOnClickListener(v -> listener.onBlockToggle(company, !company.isBlocked()));
    }

    @Override
    public int getItemCount() {
        return companyList.size();
    }

    public void updateList(List<Company> filteredList) {
        this.companyList = filteredList;
        notifyDataSetChanged();
    }

    static class CompanyViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvIndustry, tvRating, tvStatus;
        Button btnView, btnDelete, btnBlock;
        ImageView imgCompany;

        public CompanyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCompanyName);
            tvIndustry = itemView.findViewById(R.id.tvIndustry);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnView = itemView.findViewById(R.id.btnView);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnBlock = itemView.findViewById(R.id.btnBlock);
            imgCompany = itemView.findViewById(R.id.imgCompany);
        }
    }
}
