package com.example.itmba2_b33project;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.itmba2_b33project.GalleryAdapter;
import com.example.itmba2_b33project.R;
import com.example.itmba2_b33project.models.Memory;
import com.example.itmba2_b33project.utils.MemoryDatabaseHelper;

import java.util.List;

public class Gallery extends AppCompatActivity {

    private GridView galleryGrid;
    private List<Memory> memoryList; // comes from DBHelper
    private GalleryAdapter adapter;

    private RelativeLayout fullscreenContainer;
    private ImageView fullscreenImage;
    private ImageButton closeButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        galleryGrid = findViewById(R.id.galleryGrid);
        fullscreenContainer = findViewById(R.id.fullscreenContainer);
        fullscreenImage = findViewById(R.id.fullscreenImage);
        closeButton = findViewById(R.id.closeButton);
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(Gallery.this, ActivityDashboard.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });

        MemoryDatabaseHelper dbHelper = new MemoryDatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("TripBuddyPrefs", MODE_PRIVATE);
        int userId = prefs.getInt("loggedInUserId", -1);
        memoryList = dbHelper.getMemoriesForUser(userId);



       ;
         adapter = new GalleryAdapter(this, memoryList);
        galleryGrid.setAdapter(adapter);


        galleryGrid.setOnItemClickListener((parent, view, position, id) -> {
            Memory selectedMemory = memoryList.get(position);

            // Show fullscreen
            fullscreenContainer.setVisibility(View.VISIBLE);

            // Load the image (from path/URI)
            fullscreenImage.setImageURI(Uri.parse(selectedMemory.getImagePath()));

            // Optional: play audio if it exists
            if (selectedMemory.getAudioPath() != null) {
              onItemClick(selectedMemory);
            }
        });

        // Close fullscreen
        closeButton.setOnClickListener(v -> fullscreenContainer.setVisibility(View.GONE));
    }

    public void onItemClick(Memory memory) {

        Dialog dialog = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_fullscreen_photo);


        ImageView imageView = dialog.findViewById(R.id.fullscreenImage);
        Button btnPlayMusic = dialog.findViewById(R.id.btnPlayMusic);
        Button btnClose = dialog.findViewById(R.id.btnClose);


        imageView.setImageURI(Uri.parse(memory.getImagePath()));

        // Prepare MediaPlayer for music
        MediaPlayer mediaPlayer = null;
        if (memory.getAudioPath() != null) {
            mediaPlayer = MediaPlayer.create(this, Uri.parse(memory.getAudioPath()));
        }

        MediaPlayer finalMediaPlayer = mediaPlayer;

        // Play/pause button
        btnPlayMusic.setOnClickListener(v -> {
            if (finalMediaPlayer != null) {
                if (finalMediaPlayer.isPlaying()) {
                    finalMediaPlayer.pause();
                    btnPlayMusic.setText("Play Music");
                } else {
                    finalMediaPlayer.start();
                    btnPlayMusic.setText("Pause Music");
                }
            } else {
                Toast.makeText(this, "No music for this memory", Toast.LENGTH_SHORT).show();
            }
        });

        // Close button
        btnClose.setOnClickListener(v -> {
            if (finalMediaPlayer != null) {
                finalMediaPlayer.release();
            }
            dialog.dismiss();
         fullscreenContainer.setVisibility(View.GONE);
        });

        // Finally show the dialog
        dialog.show();
    }

}
