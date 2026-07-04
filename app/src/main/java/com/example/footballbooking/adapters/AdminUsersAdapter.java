package com.example.footballbooking.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballbooking.R;
import com.example.footballbooking.models.User;

import java.util.ArrayList;
import java.util.List;

public class AdminUsersAdapter extends RecyclerView.Adapter<AdminUsersAdapter.UserViewHolder> {

    private List<User> users = new ArrayList<>();
    private final UserClickListener editListener;
    private final UserClickListener deleteListener;

    public interface UserClickListener {
        void onClick(User user);
    }

    public AdminUsersAdapter(UserClickListener editListener,
                             UserClickListener deleteListener) {
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    public void setUsers(List<User> list) {
        users = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = users.get(position);
        holder.tvId.setText(String.valueOf(user.getId()));

        holder.tvName.setText(user.getName());
        holder.tvEmail.setText(user.getEmail());

        // Avatar: chữ cái đầu
        if (user.getName() != null && !user.getName().isEmpty()) {
            holder.tvAvatar.setText(
                    user.getName().substring(0, 1).toUpperCase()
            );
        }

        // Role + màu
        if ("admin".equalsIgnoreCase(user.getRole())) {
            holder.tvRole.setText("ADMIN");
            holder.tvRole.setBackgroundResource(R.drawable.bg_role_admin);
        } else {
            holder.tvRole.setText("USER");
            holder.tvRole.setBackgroundResource(R.drawable.bg_role_user);
        }


        holder.btnEdit.setOnClickListener(v -> editListener.onClick(user));
        holder.btnDelete.setOnClickListener(v -> deleteListener.onClick(user));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {

        TextView tvId, tvAvatar, tvName, tvEmail, tvRole;
        ImageButton btnEdit, btnDelete;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tvId);
            tvAvatar = itemView.findViewById(R.id.tvAvatar);
            tvName = itemView.findViewById(R.id.tvName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvRole = itemView.findViewById(R.id.tvRole);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
