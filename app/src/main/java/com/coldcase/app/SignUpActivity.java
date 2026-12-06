package com.coldcase.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SignUpActivity extends AppCompatActivity {

    private EditText fullNameInput;
    private EditText matriculeInput;
    private EditText passwordInput;
    private EditText confirmPasswordInput;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        fullNameInput = findViewById(R.id.signUpFullNameInput);
        matriculeInput = findViewById(R.id.signUpMatriculeInput);
        passwordInput = findViewById(R.id.signUpPasswordInput);
        confirmPasswordInput = findViewById(R.id.signUpConfirmPasswordInput);

        findViewById(R.id.signUpButton).setOnClickListener(v -> performSignUp());

        findViewById(R.id.openLoginButton).setOnClickListener(v -> finish());
    }

    private void performSignUp() {
        String fullName = fullNameInput.getText().toString().trim();
        String matricule = matriculeInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();

        if (fullName.isEmpty()) {
            fullNameInput.setError("Enter your full name");
            fullNameInput.requestFocus();
            return;
        }

        if (matricule.isEmpty()) {
            matriculeInput.setError("Enter your agent badge ID");
            matriculeInput.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            passwordInput.setError("Create a password");
            passwordInput.requestFocus();
            return;
        }

        if (password.length() < 4) {
            passwordInput.setError("Password must be at least 4 characters long");
            passwordInput.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            confirmPasswordInput.setError("Passwords do not match");
            confirmPasswordInput.requestFocus();
            return;
        }

        executor.execute(() -> {
            UserDao userDao = CaseDatabase.getDatabase(getApplicationContext()).userDao();

            User existing = userDao.getUserByMatricule(matricule);
            if (existing != null) {
                runOnUiThread(() -> {
                    matriculeInput.setError("This badge ID is already registered");
                    matriculeInput.requestFocus();
                });
                return;
            }

            User newUser = new User(fullName, matricule, password, System.currentTimeMillis());
            userDao.insert(newUser);

            runOnUiThread(() -> {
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
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
