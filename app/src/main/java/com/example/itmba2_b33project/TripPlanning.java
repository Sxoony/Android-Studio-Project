package com.example.itmba2_b33project;

import android.app.DatePickerDialog;
import android.content.Context;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.datepicker.MaterialPickerOnPositiveButtonClickListener;
import android.content.Intent;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.util.Pair;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import com.example.itmba2_b33project.models.User;
import com.example.itmba2_b33project.utils.MemoryDatabaseHelper;
import com.example.itmba2_b33project.utils.TripStorage;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.example.itmba2_b33project.models.Trip;

public class TripPlanning extends AppCompatActivity {




    // UI elements
    private Button btnBudgetSummary;
    private EditText edtDestination, edtExtraExpenses,edtNotes;

    private Spinner spnActivities;
    private TextView txtBudgetSummary;

    // Activity prices array


    // Cumulative cost variable
    double cumulativeCost = 15000;//base trip cost
double activityCost=0;
int [] activities ={0,400,1000,200,1000,800,50};
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable edge-to-edge UI
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_trip_planning);

        // Apply system window insets padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize spinner and adapter
        spnActivities = findViewById(R.id.spnActivity);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.Activities,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spnActivities.setAdapter(adapter);
        List<String> selectedActivities = new ArrayList<>();

        // Initialize other UI elements
        edtDestination = findViewById(R.id.edtPlanningDestination);
        edtExtraExpenses = findViewById(R.id.edtPlanningExpenses);
        edtNotes = findViewById(R.id.edtNotes);

        txtBudgetSummary = findViewById(R.id.txtPlanningBudget);
        btnBudgetSummary = findViewById(R.id.btnGoToBudgetSummary);
        MaterialDatePicker.Builder<Pair<Long, Long>> builder =
                MaterialDatePicker.Builder.dateRangePicker();
        builder.setTitleText("Select Dates");

        MaterialDatePicker<Pair<Long, Long>> picker = builder.build();
        Button dateRangeBtn = findViewById(R.id.dateButton);
        dateRangeBtn.setOnClickListener(v -> picker.show(getSupportFragmentManager(), "DATE_RANGE_PICKER"));
        picker.addOnPositiveButtonClickListener(
                (MaterialPickerOnPositiveButtonClickListener<Pair<Long, Long>>) selection -> {
                    String start = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            .format(new Date(selection.first));
                    String end = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            .format(new Date(selection.second));
                    dateRangeBtn.setText(start + " - " + end);
                }
        );
        // Button click listener for calculating total and moving to BudgetSummary screen
        btnBudgetSummary.setOnClickListener(v -> {
            String destination = edtDestination.getText().toString().trim();

            if (destination.isEmpty()) {
                edtDestination.setError("Please enter a destination");
                return;
            }


            picker.addOnPositiveButtonClickListener(selection -> {
                long start = selection.first;
                long end = selection.second;

                if (start > end) {
                    Toast.makeText(this, "Invalid range: start must be before end!", Toast.LENGTH_SHORT).show();
                } else {
                    String startStr = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date(start));
                    String endStr = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date(end));
                    dateRangeBtn.setText(startStr + " - " + endStr);
                }
            });

            double extraExpenses = 0;
            if (!edtExtraExpenses.getText().toString().trim().isEmpty()) {
                extraExpenses = Double.parseDouble(edtExtraExpenses.getText().toString().trim());
            }

            Trip currentTrip = new Trip(destination, selectedActivities, extraExpenses);
            MemoryDatabaseHelper dbHelper = new MemoryDatabaseHelper(this);

            SharedPreferences prefs = getSharedPreferences("TripBuddyPrefs", MODE_PRIVATE);
            int userId = prefs.getInt("loggedInUserId", -1);

            if (userId == -1) {
                // not logged in, go to login screen
                startActivity(new Intent(this, Login.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
                return;
            }

            dbHelper.insertTrip (userId, currentTrip.getDestination(),
                    currentTrip.getExtraExpenses(), String.join(", ", currentTrip.getActivities()));

             String tripJson = new Gson().toJson(currentTrip);

            // Pass trip object to BudgetSummary
            Intent intent = new Intent(TripPlanning.this, BudgetSummary.class);
            intent.putExtra("trip_data", tripJson); // send as JSON
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });


        // Spinner selection listener
        spnActivities.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (activities[pos] != 0){
                    activityCost+=activities[pos];
                    selectedActivities.add(spnActivities.getSelectedItem().toString());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                Toast.makeText(TripPlanning.this, "Please select an activity", Toast.LENGTH_SHORT).show();
            }
        });
        edtExtraExpenses.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                updateBudgetSummary(); // recalc whenever text changes
            }
        });
    }

    private void updateBudgetSummary() {
        if (!edtExtraExpenses.getText().toString().isEmpty()) {
            try {
              int  value = Integer.parseInt(edtExtraExpenses.getText().toString().trim());
                if (value>0) {
                    cumulativeCost =15000 +activityCost+ value;

                }else{
                    Toast.makeText(TripPlanning.this, "Enter a Positive number.", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                edtExtraExpenses.setError("Only whole numbers are allowed");
            }
        }
        txtBudgetSummary.setText("Total Budget: R" + cumulativeCost);
    }



}
