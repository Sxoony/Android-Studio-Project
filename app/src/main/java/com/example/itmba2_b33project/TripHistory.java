package com.example.itmba2_b33project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.itmba2_b33project.models.Trip;
import com.example.itmba2_b33project.models.User;
import com.example.itmba2_b33project.utils.MemoryDatabaseHelper;
import com.example.itmba2_b33project.utils.TripStorage;

import java.util.ArrayList;
import java.util.List;

public class TripHistory extends AppCompatActivity {


private Button btnBackToMain;
private TextView txtTrips;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_trip_history);

        btnBackToMain = findViewById(R.id.btnTripHistoryBackToMain);
txtTrips=findViewById(R.id.txtTrips);
        MemoryDatabaseHelper dbHelper = new MemoryDatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("TripBuddyPrefs", MODE_PRIVATE);
        int userId = prefs.getInt("loggedInUserId", -1);

        if (userId ==-1) {
            // not logged in, go to login screen
            startActivity(new Intent(this, Login.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
            return;
        }

        List<Trip> trips = dbHelper.getTripsForUser(userId);

        txtTrips.setText(""); // reset text
        for (Trip trip : trips) {
            String activities = trip.getActivities() != null ? String.join(", ", trip.getActivities()) : "None";
            String s = "\n\nDestination: " + trip.getDestination() +

                    "\nActivities: " + activities +
                    "\nExtra Expenses: R" + trip.getExtraExpenses() +
                    "\nTotal Cost: R" + trip.getTotalCost();
            txtTrips.append(s);


    }


        btnBackToMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TripHistory.this, ActivityDashboard.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });
    }
}