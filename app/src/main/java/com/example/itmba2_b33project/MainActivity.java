package com.example.itmba2_b33project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.itmba2_b33project.utils.AppPreference;

public class MainActivity extends AppCompatActivity {
    private AppPreference themePrefManager;
    @Override

    protected void onCreate(Bundle savedInstanceState) {

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);
        themePrefManager = new AppPreference(this);

        // Apply theme before loading layout
        if (themePrefManager.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

            if (isLoggedIn) {
            Intent intent = new Intent(MainActivity.this, ActivityDashboard.class);
            startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

            } else {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    // Go to LoginActivity

                    SharedPreferences prefs = getSharedPreferences("TripBuddyPrefs", MODE_PRIVATE);
                    boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);
                    int userId = prefs.getInt("loggedInUserId", -1);
                    if (isLoggedIn && userId!=-1) {
                        // user already logged in → go straight to dashboard
                        startActivity(new Intent(MainActivity.this, ActivityDashboard.class));
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
                    } else {
                        // show login/registration
                        startActivity(new Intent(MainActivity.this, Login.class));
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
                    }


                }
            }, 2000);



            }

    }

}