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
import com.example.job_portal.model.User;
import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.job_portal.R;
import com.example.job_portal.database.SQLiteHelper;
import com.example.job_portal.model.User;

import java.util.ArrayList;

import java.util.List;
public class ManageUsersAdapter  extends RecyclerView.Adapter<ManageUsersAdapter.UserViewHolder>{


    Context context;
    ArrayList<User> userList;
    SQLiteHelper db;

    public ManageUsersAdapter(Context context, ArrayList<User> userList, SQLiteHelper db) {
        this.context = context;
        this.userList = userList;
        this.db = db;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);

        holder.tvUserName.setText(user.getName());
        holder.tvUserEmail.setText(user.getEmail());
        holder.tvUserRole.setText("Role: " + user.getRole());
        holder.tvUserStatus.setText("Status: " + user.getStatus());
        holder.tvUserDate.setText("Registered: " + user.getRegistrationDate());


        // Toggle Status Button
        holder.btnToggleStatus.setOnClickListener(v -> {
            String newStatus = user.getStatus().equalsIgnoreCase("active") ? "inactive" : "active";
            boolean updated = db.updateUserStatus(user.getEmail(), newStatus);

            if (updated) {
                user.setStatus(newStatus);
                notifyItemChanged(position);
                Toast.makeText(context, "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Failed to update status", Toast.LENGTH_SHORT).show();
            }
        });


        // Delete Button
        holder.btnDeleteUser.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Confirmation")
                    .setMessage("Are you sure to delete this user?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        boolean deleted = db.deleteUserByEmail(user.getEmail());
                        if (deleted) {
                            userList.remove(position);
                            notifyItemRemoved(position);
                            Toast.makeText(context, "User deleted", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Failed to delete user", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {

        TextView tvUserName, tvUserEmail, tvUserRole, tvUserStatus, tvUserDate;
        Button btnToggleStatus, btnDeleteUser;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvUserRole = itemView.findViewById(R.id.tvUserRole);
            tvUserStatus = itemView.findViewById(R.id.tvUserStatus);
            tvUserDate = itemView.findViewById(R.id.tvUserDate);
            btnToggleStatus = itemView.findViewById(R.id.btnToggleStatus);
            btnDeleteUser = itemView.findViewById(R.id.btnDeleteUser);
        }
    }
}
