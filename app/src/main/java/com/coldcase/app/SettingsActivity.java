package com.coldcase.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends AppCompatActivity {

    public static final String PREF_KEY_LANGUAGE = "app_language";
    public static final String PREF_KEY_NOTIFICATIONS = "notifications_enabled";

    private TextView agentNameText;
    private TextView agentMatriculeText;
    private Spinner languageSpinner;
    private SwitchMaterial notificationSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        agentNameText = findViewById(R.id.settingsAgentName);
        agentMatriculeText = findViewById(R.id.settingsAgentMatricule);
        languageSpinner = findViewById(R.id.settingsLanguageSpinner);
        notificationSwitch = findViewById(R.id.settingsNotificationSwitch);

        // Language Spinner Setup
        String[] languages = {"Français", "English"};
        ArrayAdapter<String> langAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                languages
        );
        langAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        languageSpinner.setAdapter(langAdapter);

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
        boolean notifsEnabled = prefs.getBoolean(PREF_KEY_NOTIFICATIONS, true);
        notificationSwitch.setChecked(notifsEnabled);

        notificationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(PREF_KEY_NOTIFICATIONS, isChecked).apply();
            Toast.makeText(
                    this,
                    isChecked ? "Notifications activées" : "Notifications désactivées",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Click listeners
        findViewById(R.id.settingsBackButton).setOnClickListener(v -> finish());
        findViewById(R.id.cardProfileSection).setOnClickListener(v -> {
            startActivity(new Intent(SettingsActivity.this, ProfileActivity.class));
        });
        findViewById(R.id.cardAboutSection).setOnClickListener(v -> showAboutDialog());
        findViewById(R.id.settingsLogoutButton).setOnClickListener(v -> performLogout());

        loadAgentInfo();
    }

    private void loadAgentInfo() {
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
        String name = prefs.getString(LoginActivity.KEY_CURRENT_NAME, "Agent Principal");
        String matricule = prefs.getString(LoginActivity.KEY_CURRENT_MATRICULE, "ADMIN");

        agentNameText.setText(name);
        agentMatriculeText.setText("Matricule: " + matricule);
    }

    private void showAboutDialog() {
        StringBuilder info = new StringBuilder();
        info.append("APPLICATION COLDCASE\n");
        info.append("Système Central d'Investigation et de Gestion des Affaires Non Résolues.\n\n");
        info.append("Version: 1.0 (Build 2026)\n");
        info.append("Sécurité: Chiffrement local Room SQLite\n");
        info.append("République Tunisienne • Direction Générale de la Sûreté Nationale");

        new MaterialAlertDialogBuilder(this)
                .setTitle("À Propos de ColdCase")
                .setMessage(info.toString())
                .setPositiveButton("Fermer", null)
                .show();
    }

    private void performLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Se déconnecter")
                .setMessage("Voulez-vous vraiment vous déconnecter de votre session agent ?")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Déconnexion", (dialog, which) -> {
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
