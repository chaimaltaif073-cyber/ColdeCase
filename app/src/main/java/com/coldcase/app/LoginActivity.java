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

public class LoginActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "ColdCaseAuthPrefs";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
    public static final String KEY_CURRENT_MATRICULE = "current_matricule";
    public static final String KEY_CURRENT_NAME = "current_name";

    private EditText matriculeInput;
    private EditText passwordInput;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if user is already logged in
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (prefs.getBoolean(KEY_IS_LOGGED_IN, false)) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        matriculeInput = findViewById(R.id.loginMatriculeInput);
        passwordInput = findViewById(R.id.loginPasswordInput);

        findViewById(R.id.loginButton).setOnClickListener(v -> performLogin());

        findViewById(R.id.openSignUpButton).setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
        });

        // Seed default admin agent if users table is empty
        seedDefaultAgentIfEmpty();
    }

    private void seedDefaultAgentIfEmpty() {
        executor.execute(() -> {
            UserDao userDao = CaseDatabase.getDatabase(getApplicationContext()).userDao();
            if (userDao.getUserCount() == 0) {
                User defaultUser = new User(
                        "Agent Principal",
                        "ADMIN",
                        "123456",
                        System.currentTimeMillis()
                );
                userDao.insert(defaultUser);
            }
        });
    }

    private void performLogin() {
        String matricule = matriculeInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (matricule.isEmpty()) {
            matriculeInput.setError("Veuillez saisir votre matricule");
            matriculeInput.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            passwordInput.setError("Veuillez saisir votre mot de passe");
            passwordInput.requestFocus();
            return;
        }

        executor.execute(() -> {
            UserDao userDao = CaseDatabase.getDatabase(getApplicationContext()).userDao();
            User user = userDao.login(matricule, password);

            runOnUiThread(() -> {
                if (user != null) {
                    SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                    prefs.edit()
                            .putBoolean(KEY_IS_LOGGED_IN, true)
                            .putString(KEY_CURRENT_MATRICULE, user.getMatricule())
                            .putString(KEY_CURRENT_NAME, user.getFullName())
                            .apply();

                    Toast.makeText(
                            this,
                            "Connexion réussie. Bienvenue, Agent " + user.getMatricule() + "!",
                            Toast.LENGTH_SHORT
                    ).show();

                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                } else {
                    Toast.makeText(
                            this,
                            "Matricule ou mot de passe incorrect.",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
