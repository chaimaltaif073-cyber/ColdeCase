package com.coldcase.app;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.coldcase.app.databinding.ActivityAddWitnessBinding;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddWitnessActivity extends BaseActivity {

    private ActivityAddWitnessBinding binding;

    private int caseId;
    private int witnessId = -1;

    private Witness existingWitness;
    private WitnessViewModel witnessViewModel;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddWitnessBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        caseId = getIntent().getIntExtra("CASE_ID", -1);
        witnessId = getIntent().getIntExtra("WITNESS_ID", -1);

        if (caseId == -1) {
            Toast.makeText(this, "Invalid case.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        witnessViewModel = new ViewModelProvider(this).get(WitnessViewModel.class);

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
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.witnessReliabilitySpinner.setAdapter(spinnerAdapter);

        binding.addWitnessBackButton.setOnClickListener(v -> finish());
        binding.saveWitnessButton.setOnClickListener(v -> saveWitness());

        if (witnessId != -1) {
            loadWitnessForEditing();
        }
    }

    private void loadWitnessForEditing() {
        executor.execute(() -> {
            existingWitness = CaseDatabase.getDatabase(getApplicationContext())
                    .witnessDao()
                    .getWitnessById(witnessId);

            runOnUiThread(() -> {
                if (existingWitness == null) {
                    Toast.makeText(this, "Witness record not found.", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                binding.witnessNameInput.setText(existingWitness.getName());
                if (existingWitness.getAge() > 0) {
                    binding.witnessAgeInput.setText(String.valueOf(existingWitness.getAge()));
                }
                binding.witnessContactInput.setText(existingWitness.getContact());
                binding.witnessInterviewDateInput.setText(existingWitness.getInterviewDate());
                binding.witnessStatementInput.setText(existingWitness.getStatement());

                String[] reliabilities = {
                        "High",
                        "Medium",
                        "Low",
                        "Unknown"
                };

                for (int i = 0; i < reliabilities.length; i++) {
                    if (reliabilities[i].equalsIgnoreCase(existingWitness.getReliability())) {
                        binding.witnessReliabilitySpinner.setSelection(i);
                        break;
                    }
                }

                binding.addWitnessHeading.setText("EDIT WITNESS");
            });
        });
    }

    private void saveWitness() {
        String name = binding.witnessNameInput.getText().toString().trim();
        String ageStr = binding.witnessAgeInput.getText().toString().trim();
        String contact = binding.witnessContactInput.getText().toString().trim();
        String reliability = binding.witnessReliabilitySpinner.getSelectedItem().toString();
        String interviewDate = binding.witnessInterviewDateInput.getText().toString().trim();
        String statement = binding.witnessStatementInput.getText().toString().trim();

        if (name.isEmpty()) {
            binding.witnessNameInput.setError("Enter witness full name.");
            binding.witnessNameInput.requestFocus();
            return;
        }

        if (statement.isEmpty()) {
            binding.witnessStatementInput.setError("Enter witness statement.");
            binding.witnessStatementInput.requestFocus();
            return;
        }

        int age = 0;
        if (!ageStr.isEmpty()) {
            try {
                age = Integer.parseInt(ageStr);
            } catch (NumberFormatException e) {
                binding.witnessAgeInput.setError("Enter a valid age.");
                binding.witnessAgeInput.requestFocus();
                return;
            }
        }

        int finalAge = age;

        if (witnessId == -1) {
            Witness witness = new Witness(
                    caseId, name, finalAge, contact, statement, reliability, interviewDate, System.currentTimeMillis()
            );

            witnessViewModel.insert(witness, () -> {
                Toast.makeText(this, "Witness added successfully.", Toast.LENGTH_SHORT).show();
                finish();
            });
        } else {
            existingWitness.setName(name);
            existingWitness.setAge(finalAge);
            existingWitness.setContact(contact);
            existingWitness.setReliability(reliability);
            existingWitness.setInterviewDate(interviewDate);
            existingWitness.setStatement(statement);

            witnessViewModel.update(existingWitness, () -> {
                Toast.makeText(this, "Witness record updated successfully.", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
