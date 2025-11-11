package com.example.itmba2_b33project;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.Switch;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import com.example.itmba2_b33project.utils.AppPreference;
import com.example.itmba2_b33project.utils.MusicManager;

public class Settings extends AppCompatActivity {
private Button btnSettingsToDash;
    private AppPreference themePrefManager;
    private MediaPlayer mediaPlayer;
private Switch switchMode, switchMusic;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        themePrefManager = new AppPreference(this);
switchMode=findViewById(R.id.switchLightMode);
switchMusic=findViewById(R.id.switchMusicToggle);
        switchMode.setChecked(themePrefManager.isDarkMode());
        switchMusic.setChecked(themePrefManager.isMusicAllowed());
        btnSettingsToDash=findViewById(R.id.btnSettingsToDash);
        btnSettingsToDash.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Settings.this, ActivityDashboard.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });
        switchMode.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                themePrefManager.setDarkMode(isChecked);

                if (isChecked) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                }

                // Optional: recreate() to apply immediately
                recreate();
            }
        });
        switchMusic.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                themePrefManager.setAllowMusic(isChecked);
            }
        });
        switchMusic.setOnCheckedChangeListener((buttonView, isChecked) -> {
            themePrefManager.setAllowMusic(isChecked);

            if (!isChecked) {
                MusicManager.stop();
            }
        });
    }
}