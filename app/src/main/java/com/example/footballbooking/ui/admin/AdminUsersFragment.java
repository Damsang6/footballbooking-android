package com.example.footballbooking.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballbooking.R;
import com.example.footballbooking.adapters.AdminUsersAdapter;
import com.example.footballbooking.models.User;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class AdminUsersFragment extends Fragment {

    private RecyclerView rvUsers;
    private FloatingActionButton fabAddUser;
    private AdminUsersAdapter adapter;
    private AdminUsersViewModel viewModel;

    public AdminUsersFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_users, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewModel();
        setupRecyclerView();
        setupListeners();
        observeViewModel();

        viewModel.loadUsers();
    }

    // ============================================================
    // INIT UI
    // ============================================================
    private void initViews(View root) {
        rvUsers = root.findViewById(R.id.rvUsers);
        fabAddUser = root.findViewById(R.id.fabAddUser);
    }

    private void setupRecyclerView() {
        adapter = new AdminUsersAdapter(user -> {
            // Xử lý click item, ví dụ sửa người dùng
            Toast.makeText(getContext(), "Edit user: " + user.getName(), Toast.LENGTH_SHORT).show();
            // startActivity(new Intent(getActivity(), AdminEditUserActivity.class));
        }, user -> {
            // Xử lý xóa người dùng
            viewModel.deleteUser(user);
        });

        rvUsers.setLayoutManager(new LinearLayoutManager(getContext()));
        rvUsers.setAdapter(adapter);
    }

    private void setupListeners() {
        fabAddUser.setOnClickListener(v -> {
            // Mở Activity thêm user
            Toast.makeText(getContext(), "Add new user", Toast.LENGTH_SHORT).show();
            // startActivity(new Intent(getActivity(), AdminAddUserActivity.class));
        });
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(AdminUsersViewModel.class);
    }

    private void observeViewModel() {
        viewModel.getUsersLiveData().observe(getViewLifecycleOwner(), users -> {
            adapter.setUsers(users);
        });

        viewModel.getMessage().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && getContext() != null) {
                Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
