package com.coldcase.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileActivity extends AppCompatActivity {

    private EditText fullNameInput;
    private EditText matriculeInput;
    private EditText currentPasswordInput;
    private EditText newPasswordInput;

    private String currentMatricule;
    private User currentUser;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        fullNameInput = findViewById(R.id.profileFullNameInput);
        matriculeInput = findViewById(R.id.profileMatriculeInput);
        currentPasswordInput = findViewById(R.id.profileCurrentPasswordInput);
        newPasswordInput = findViewById(R.id.profileNewPasswordInput);

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
        currentMatricule = prefs.getString(LoginActivity.KEY_CURRENT_MATRICULE, "AGENT");

        matriculeInput.setText(currentMatricule);

        findViewById(R.id.profileBackButton).setOnClickListener(v -> finish());
        findViewById(R.id.saveProfileButton).setOnClickListener(v -> saveProfile());

        loadUserProfile();
    }

    private void loadUserProfile() {
        executor.execute(() -> {
            UserDao userDao = CaseDatabase.getDatabase(getApplicationContext()).userDao();
            currentUser = userDao.getUserByMatricule(currentMatricule);

            runOnUiThread(() -> {
                if (currentUser != null) {
                    fullNameInput.setText(currentUser.getFullName());
                    matriculeInput.setText(currentUser.getMatricule());
                }
            });
        });
    }

    private void saveProfile() {
        String newFullName = fullNameInput.getText().toString().trim();
        String currentPass = currentPasswordInput.getText().toString().trim();
        String newPass = newPasswordInput.getText().toString().trim();

        if (newFullName.isEmpty()) {
            fullNameInput.setError("Veuillez saisir votre nom");
            fullNameInput.requestFocus();
            return;
        }

        boolean changingPassword = !newPass.isEmpty();

        if (changingPassword) {
            if (currentUser != null && !currentUser.getPassword().equals(currentPass)) {
                currentPasswordInput.setError("Mot de passe actuel incorrect");
                currentPasswordInput.requestFocus();
                return;
            }

            if (newPass.length() < 4) {
                newPasswordInput.setError("Le nouveau mot de passe doit contenir au moins 4 caractères");
                newPasswordInput.requestFocus();
                return;
            }
        }

        executor.execute(() -> {
            UserDao userDao = CaseDatabase.getDatabase(getApplicationContext()).userDao();

            if (currentUser != null) {
                currentUser.setFullName(newFullName);
                if (changingPassword) {
                    currentUser.setPassword(newPass);
                }
                userDao.update(currentUser);
            }

            runOnUiThread(() -> {
                SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
                prefs.edit().putString(LoginActivity.KEY_CURRENT_NAME, newFullName).apply();

                Toast.makeText(this, "Profil mis à jour avec succès.", Toast.LENGTH_SHORT).show();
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
