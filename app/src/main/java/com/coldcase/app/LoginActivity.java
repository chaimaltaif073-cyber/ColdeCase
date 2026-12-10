package com.coldcase.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.coldcase.app.databinding.ActivityLoginBinding;

public class LoginActivity extends BaseActivity {

    public static final String PREFS_NAME = "ColdCaseAuthPrefs";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
    public static final String KEY_CURRENT_MATRICULE = "current_matricule";
    public static final String KEY_CURRENT_NAME = "current_name";

    private ActivityLoginBinding binding;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (prefs.getBoolean(KEY_IS_LOGGED_IN, false)) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        userViewModel.getLoggedInUserLiveData().observe(this, user -> {
            if (user != null) {
                SharedPreferences p = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                p.edit()
                        .putBoolean(KEY_IS_LOGGED_IN, true)
                        .putString(KEY_CURRENT_MATRICULE, user.getMatricule())
                        .putString(KEY_CURRENT_NAME, user.getFullName())
                        .apply();

                Toast.makeText(
                        this,
                        "Login successful. Welcome, Agent " + user.getMatricule() + "!",
                        Toast.LENGTH_SHORT
                ).show();

                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Invalid badge ID or password.", Toast.LENGTH_SHORT).show();
            }
        });

        binding.loginButton.setOnClickListener(v -> performLogin());

        binding.openSignUpButton.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
        });

        userViewModel.seedDefaultAgentIfEmpty();
    }

    private void performLogin() {
        String matricule = binding.loginMatriculeInput.getText().toString().trim();
        String password = binding.loginPasswordInput.getText().toString().trim();

        if (matricule.isEmpty()) {
            binding.loginMatriculeInput.setError("Please enter your agent badge ID");
            binding.loginMatriculeInput.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            binding.loginPasswordInput.setError("Please enter your password");
            binding.loginPasswordInput.requestFocus();
            return;
        }

        userViewModel.login(matricule, password);
    }
}
