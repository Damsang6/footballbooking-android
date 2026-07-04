package com.example.footballbooking.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.footballbooking.LoginActivity;
import com.example.footballbooking.R;
import com.example.footballbooking.models.User;

public class ProfileFragment extends Fragment {

    // ================= UI =================
    private TextView tvUserName, tvUserRole, tvUserEmail, tvUserPhone, tvJoinDate;
    private TextView tvWalletBalance;
    private Button btnLogout, btnEditProfile;

    // ================= DATA =================
    private ProfileViewModel viewModel;

    // ✅ launcher nhận dữ liệu update từ EditProfileActivity
    private ActivityResultLauncher<Intent> editProfileLauncher;

    public ProfileFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewModel();
        setupLauncher();          // ✅ thêm launcher
        observeViewModel();
        setupListeners();

        // Load dữ liệu user và ví
        viewModel.loadUserProfile();
        viewModel.loadWalletBalance();
    }

    // ============================================================
    // INIT UI
    // ============================================================
    private void initViews(View root) {
        tvUserName = root.findViewById(R.id.tvUserName);
        tvUserRole = root.findViewById(R.id.tvUserRole);
        tvUserEmail = root.findViewById(R.id.tvUserEmail);
        tvUserPhone = root.findViewById(R.id.tvUserPhone);
        tvJoinDate = root.findViewById(R.id.tvJoinDate);
        tvWalletBalance = root.findViewById(R.id.tvWalletBalance);
        btnLogout = root.findViewById(R.id.btnLogout);

        // ✅ Nút cập nhật thông tin
        btnEditProfile = root.findViewById(R.id.btnEditProfile);
    }

    // ============================================================
    // SETUP VIEWMODEL
    // ============================================================
    private void setupViewModel() {
        viewModel = new ViewModelProvider(
                this,
                new ProfileViewModelFactory(requireContext())
        ).get(ProfileViewModel.class);
    }

    // ============================================================
    // ✅ SETUP LAUNCHER (NHẬN USER UPDATED)
    // ============================================================
    private void setupLauncher() {
        editProfileLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == android.app.Activity.RESULT_OK
                            && result.getData() != null) {

                        User updatedUser = (User) result.getData().getSerializableExtra("user_update");

                        if (updatedUser != null) {
                            // ✅ gọi API update profile
                            viewModel.updateUserProfile(updatedUser);
                        }
                    }
                }
        );
    }

    // ============================================================
    // OBSERVE DATA
    // ============================================================
    private void observeViewModel() {

        // user
        viewModel.getUserData().observe(getViewLifecycleOwner(), this::updateUserUI);

        // wallet
        viewModel.getWalletBalance().observe(getViewLifecycleOwner(), balance -> {
            if (balance != null) {
                tvWalletBalance.setText(
                        "Số dư ví: " + String.format("%,.0f VND", balance)
                );
            }
        });

        // message
        viewModel.getMessage().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && getContext() != null) {
                Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });

        // logout
        viewModel.getLogoutSuccess().observe(getViewLifecycleOwner(), success -> {
            if (success) handleLogout();
        });
    }

    // ============================================================
    // UPDATE UI USER
    // ============================================================
    private void updateUserUI(User user) {
        if (user == null) return;

        tvUserName.setText(user.getName() != null ? user.getName() : "Chưa cập nhật");
        tvUserRole.setText(viewModel.getRoleDisplayText(user.getRole()));
        tvUserEmail.setText(user.getEmail() != null ? user.getEmail() : "Chưa cập nhật");
        tvUserPhone.setText(user.getPhone() != null ? user.getPhone() : "Chưa cập nhật");
        tvJoinDate.setText(viewModel.formatJoinDate(user.getCreatedAt()));
    }

    // ============================================================
    // LISTENERS
    // ============================================================
    private void setupListeners() {

        // ✅ cập nhật profile
        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), EditProfileActivity.class);
            editProfileLauncher.launch(intent);
        });

        // logout
        btnLogout.setOnClickListener(v -> viewModel.logout());
    }

    // ============================================================
    // LOGOUT HANDLER
    // ============================================================
    private void handleLogout() {
        if (getActivity() == null) return;

        Toast.makeText(getContext(), "Đã đăng xuất", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);

        getActivity().finish();
    }
}
