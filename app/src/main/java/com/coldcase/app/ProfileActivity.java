package com.coldcase.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.coldcase.app.databinding.ActivityProfileBinding;

public class ProfileActivity extends BaseActivity {

    private ActivityProfileBinding binding;
    private UserViewModel userViewModel;

    private String currentMatricule;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
        currentMatricule = prefs.getString(LoginActivity.KEY_CURRENT_MATRICULE, "AGENT");

        binding.profileMatriculeInput.setText(currentMatricule);

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        userViewModel.getCurrentUserLiveData().observe(this, user -> {
            if (user != null) {
                currentUser = user;
                binding.profileFullNameInput.setText(user.getFullName());
                binding.profileMatriculeInput.setText(user.getMatricule());
            }
        });

        binding.profileBackButton.setOnClickListener(v -> finish());
        binding.saveProfileButton.setOnClickListener(v -> saveProfile());

        loadUserProfile();
    }

    private void loadUserProfile() {
        userViewModel.loadUserByMatricule(currentMatricule);
    }

    private void saveProfile() {
        String newFullName = binding.profileFullNameInput.getText().toString().trim();
        String currentPass = binding.profileCurrentPasswordInput.getText().toString().trim();
        String newPass = binding.profileNewPasswordInput.getText().toString().trim();

        if (newFullName.isEmpty()) {
            binding.profileFullNameInput.setError("Please enter your full name");
            binding.profileFullNameInput.requestFocus();
            return;
        }

        boolean changingPassword = !newPass.isEmpty();

        if (changingPassword) {
            if (currentUser != null && !currentUser.getPassword().equals(currentPass)) {
                binding.profileCurrentPasswordInput.setError("Incorrect current password");
                binding.profileCurrentPasswordInput.requestFocus();
                return;
            }

            if (newPass.length() < 4) {
                binding.profileNewPasswordInput.setError("New password must be at least 4 characters");
                binding.profileNewPasswordInput.requestFocus();
                return;
            }
        }

        if (currentUser != null) {
            currentUser.setFullName(newFullName);
            if (changingPassword) {
                currentUser.setPassword(newPass);
            }

            userViewModel.updateUser(currentUser, () -> {
                SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
                prefs.edit().putString(LoginActivity.KEY_CURRENT_NAME, newFullName).apply();

                Toast.makeText(this, "Profile updated successfully.", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }
}
