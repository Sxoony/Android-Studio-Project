package com.example.itmba2_b33project;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.itmba2_b33project.models.Memory;
import com.example.itmba2_b33project.models.Trip;

import com.example.itmba2_b33project.utils.MemoryDatabaseHelper;
import com.example.itmba2_b33project.utils.TripStorage;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BudgetSummary extends AppCompatActivity {
private Button btnBackToMain;
private TextView txtSub, txtDiscount, txtTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_budget_summary);

        // UI bindings
        txtSub = findViewById(R.id.txtSub);
        txtDiscount = findViewById(R.id.txtDiscount);
        txtTotal = findViewById(R.id.txtTotal);
        btnBackToMain = findViewById(R.id.btnBudgetSaveTrip);

        SharedPreferences prefs = getSharedPreferences("TripBuddyPrefs", MODE_PRIVATE);
        int userId = prefs.getInt("loggedInUserId", -1);
        MemoryDatabaseHelper dbHelper = new MemoryDatabaseHelper(this);
        List<Trip> tripList = dbHelper.getTripsForUser(userId);
        String tripJson = getIntent().getStringExtra("trip_data");
        Log.d("DEBUG", "Trip JSON: " + tripJson);

        if (tripJson != null) {
            Trip currentTrip = new Gson().fromJson(tripJson, Trip.class);

            if (currentTrip != null) {
                int tripCount = tripList.size();
                double subtotal = currentTrip.getTotalCost();
                double discount = tripCount >= 3 ? subtotal * 0.10 : 0;
                double finalTotal = subtotal - discount;
                txtSub.setText(String.format("Subtotal: R%.2f", subtotal));
                txtDiscount.setText(String.format("Discount: R%.2f", discount));
                txtTotal.setText(String.format("Total: R%.2f", finalTotal));
            }
btnBackToMain.setOnClickListener(new View.OnClickListener() {
    @Override
    public void onClick(View v) {
        Intent intent= new Intent(BudgetSummary.this, ActivityDashboard.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
});


    }


}}