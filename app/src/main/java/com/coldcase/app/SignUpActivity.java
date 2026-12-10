package com.coldcase.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.coldcase.app.databinding.ActivitySignUpBinding;

public class SignUpActivity extends BaseActivity {

    private ActivitySignUpBinding binding;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignUpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        binding.signUpButton.setOnClickListener(v -> performSignUp());
        binding.openLoginButton.setOnClickListener(v -> finish());
    }

    private void performSignUp() {
        String fullName = binding.signUpFullNameInput.getText().toString().trim();
        String matricule = binding.signUpMatriculeInput.getText().toString().trim();
        String password = binding.signUpPasswordInput.getText().toString().trim();
        String confirmPassword = binding.signUpConfirmPasswordInput.getText().toString().trim();

        if (fullName.isEmpty()) {
            binding.signUpFullNameInput.setError("Enter your full name");
            binding.signUpFullNameInput.requestFocus();
            return;
        }

        if (matricule.isEmpty()) {
            binding.signUpMatriculeInput.setError("Enter your agent badge ID");
            binding.signUpMatriculeInput.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            binding.signUpPasswordInput.setError("Create a password");
            binding.signUpPasswordInput.requestFocus();
            return;
        }

        if (password.length() < 4) {
            binding.signUpPasswordInput.setError("Password must be at least 4 characters long");
            binding.signUpPasswordInput.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            binding.signUpConfirmPasswordInput.setError("Passwords do not match");
            binding.signUpConfirmPasswordInput.requestFocus();
            return;
        }

        User newUser = new User(fullName, matricule, password, System.currentTimeMillis());

        userViewModel.registerUser(
                newUser,
                () -> {
                    SharedPreferences prefs = getSharedPreferences(
                            LoginActivity.PREFS_NAME,
                            Context.MODE_PRIVATE
                    );

                    prefs.edit()
                            .putBoolean(LoginActivity.KEY_IS_LOGGED_IN, true)
                            .putString(LoginActivity.KEY_CURRENT_MATRICULE, newUser.getMatricule())
                            .putString(LoginActivity.KEY_CURRENT_NAME, newUser.getFullName())
                            .apply();

                    Toast.makeText(
                            this,
                            "Agent account created successfully. Welcome, Agent " + newUser.getMatricule() + "!",
                            Toast.LENGTH_SHORT
                    ).show();

                    Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                },
                () -> {
                    binding.signUpMatriculeInput.setError("This badge ID is already registered");
                    binding.signUpMatriculeInput.requestFocus();
                }
        );
    }
}
