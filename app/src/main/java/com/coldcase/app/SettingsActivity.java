package com.coldcase.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import com.coldcase.app.databinding.ActivitySettingsBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class SettingsActivity extends BaseActivity {

    public static final String PREF_KEY_NOTIFICATIONS = "notifications_enabled";

    private ActivitySettingsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
        boolean notifsEnabled = prefs.getBoolean(PREF_KEY_NOTIFICATIONS, true);
        binding.settingsNotificationSwitch.setChecked(notifsEnabled);
        binding.settingsNotificationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(PREF_KEY_NOTIFICATIONS, isChecked).apply();
            Toast.makeText(
                    this,
                    isChecked ? "Notifications enabled" : "Notifications disabled",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Language button click listener
        binding.languageButton.setOnClickListener(v -> {
            String[] languages = {
                    "English 🇬🇧",
                    "Français 🇫🇷"
            };

            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle(getString(R.string.choose_language))
                    .setItems(languages, (dialog, which) -> {
                        String selectedLang = (which == 0) ? "en" : "fr";
                        LanguageManager.setLanguage(this, selectedLang);

                        Toast.makeText(
                                this,
                                selectedLang.equals("fr") ? "Langue changée en Français" : "Language changed to English",
                                Toast.LENGTH_SHORT
                        ).show();

                        Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .show();
        });

        // Click listeners
        binding.settingsBackButton.setOnClickListener(v -> finish());
        binding.cardProfileSection.setOnClickListener(v -> {
            startActivity(new Intent(SettingsActivity.this, ProfileActivity.class));
        });
        binding.cardAboutSection.setOnClickListener(v -> showAboutDialog());
        binding.settingsLogoutButton.setOnClickListener(v -> performLogout());

        loadAgentInfo();
    }

    private void loadAgentInfo() {
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
        String name = prefs.getString(LoginActivity.KEY_CURRENT_NAME, "Agent Principal");
        String matricule = prefs.getString(LoginActivity.KEY_CURRENT_MATRICULE, "ADMIN");

        binding.settingsAgentName.setText(name);
        binding.settingsAgentMatricule.setText("Badge ID: " + matricule);
    }

    private void showAboutDialog() {
        StringBuilder info = new StringBuilder();
        info.append("COLDCASE INVESTIGATION SYSTEM\n");
        info.append("Central Forensic Investigation & Unsolved Case Workstation.\n\n");
        info.append("Version: 1.0 (Build 2026)\n");
        info.append("Security: Room SQLite Encrypted Storage\n");
        info.append("Republic of Tunisia • Judicial Police Central Command");

        new MaterialAlertDialogBuilder(this)
                .setTitle("About ColdCase")
                .setMessage(info.toString())
                .setPositiveButton("Close", null)
                .show();
    }

    private void performLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out of your agent session?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Log Out", (dialog, which) -> {
                    SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
                    prefs.edit().putBoolean(LoginActivity.KEY_IS_LOGGED_IN, false).apply();

                    Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAgentInfo();
    }
}
