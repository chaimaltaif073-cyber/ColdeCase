package com.coldcase.app;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddWitnessActivity extends AppCompatActivity {

    private EditText nameInput;
    private EditText ageInput;
    private EditText contactInput;
    private Spinner reliabilitySpinner;
    private EditText interviewDateInput;
    private EditText statementInput;

    private int caseId;
    private int witnessId = -1;

    private Witness existingWitness;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_witness);

        caseId = getIntent().getIntExtra("CASE_ID", -1);
        witnessId = getIntent().getIntExtra("WITNESS_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        nameInput = findViewById(R.id.witnessNameInput);
        ageInput = findViewById(R.id.witnessAgeInput);
        contactInput = findViewById(R.id.witnessContactInput);
        reliabilitySpinner = findViewById(R.id.witnessReliabilitySpinner);
        interviewDateInput = findViewById(R.id.witnessInterviewDateInput);
        statementInput = findViewById(R.id.witnessStatementInput);

        String[] reliabilities = {
                "High",
                "Medium",
                "Low",
                "Unknown"
        };

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                reliabilities
        );

        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        reliabilitySpinner.setAdapter(spinnerAdapter);

        findViewById(R.id.addWitnessBackButton)
                .setOnClickListener(v -> finish());

        findViewById(R.id.saveWitnessButton)
                .setOnClickListener(v -> saveWitness());

        if (witnessId != -1) {
            loadWitnessForEditing();
        }
    }

    private void loadWitnessForEditing() {

        executor.execute(() -> {
            existingWitness = CaseDatabase
                    .getDatabase(getApplicationContext())
                    .witnessDao()
                    .getWitnessById(witnessId);

            runOnUiThread(() -> {

                if (existingWitness == null) {
                    Toast.makeText(
                            this,
                            "Witness record not found.",
                            Toast.LENGTH_SHORT
                    ).show();
                    finish();
                    return;
                }

                nameInput.setText(existingWitness.getName());
                if (existingWitness.getAge() > 0) {
                    ageInput.setText(String.valueOf(existingWitness.getAge()));
                }
                contactInput.setText(existingWitness.getContact());
                interviewDateInput.setText(existingWitness.getInterviewDate());
                statementInput.setText(existingWitness.getStatement());

                String[] reliabilities = {
                        "High",
                        "Medium",
                        "Low",
                        "Unknown"
                };

                for (int i = 0; i < reliabilities.length; i++) {
                    if (reliabilities[i].equalsIgnoreCase(existingWitness.getReliability())) {
                        reliabilitySpinner.setSelection(i);
                        break;
                    }
                }

                TextView heading = findViewById(R.id.addWitnessHeading);
                heading.setText("EDIT WITNESS");
            });
        });
    }

    private void saveWitness() {

        String name = nameInput.getText().toString().trim();
        String ageStr = ageInput.getText().toString().trim();
        String contact = contactInput.getText().toString().trim();
        String reliability = reliabilitySpinner.getSelectedItem().toString();
        String interviewDate = interviewDateInput.getText().toString().trim();
        String statement = statementInput.getText().toString().trim();

        if (name.isEmpty()) {
            nameInput.setError("Enter witness full name.");
            nameInput.requestFocus();
            return;
        }

        if (statement.isEmpty()) {
            statementInput.setError("Enter witness statement.");
            statementInput.requestFocus();
            return;
        }

        int age = 0;
        if (!ageStr.isEmpty()) {
            try {
                age = Integer.parseInt(ageStr);
            } catch (NumberFormatException e) {
                ageInput.setError("Enter a valid age.");
                ageInput.requestFocus();
                return;
            }
        }

        int finalAge = age;

        executor.execute(() -> {

            WitnessDao dao = CaseDatabase
                    .getDatabase(getApplicationContext())
                    .witnessDao();

            if (witnessId == -1) {

                Witness witness = new Witness(
                        caseId,
                        name,
                        finalAge,
                        contact,
                        statement,
                        reliability,
                        interviewDate,
                        System.currentTimeMillis()
                );

                dao.insert(witness);

            } else {

                existingWitness.setName(name);
                existingWitness.setAge(finalAge);
                existingWitness.setContact(contact);
                existingWitness.setReliability(reliability);
                existingWitness.setInterviewDate(interviewDate);
                existingWitness.setStatement(statement);

                dao.update(existingWitness);
            }

            runOnUiThread(() -> {
                Toast.makeText(
                        this,
                        witnessId == -1
                                ? "Witness added successfully."
                                : "Witness record updated successfully.",
                        Toast.LENGTH_SHORT
                ).show();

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
