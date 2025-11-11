package com.example.itmba2_b33project;

import static android.icu.text.ListFormatter.Type.OR;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.itmba2_b33project.models.Memory;
import com.example.itmba2_b33project.utils.AppPreference;
import com.example.itmba2_b33project.utils.MemoryDatabaseHelper;
import com.example.itmba2_b33project.utils.MusicManager;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Memories extends AppCompatActivity {
private Button btnMemToGallery, btnPlay,btnStop,btnPause;
private Spinner spnMemories;
private ImageView imgMemory;
private MediaPlayer mediaPlayer;
private TextView txtNotes;
static String audioPath;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_memories);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
               //UI Bindings
        btnPlay=findViewById(R.id.btnPlay);
        btnPause=findViewById(R.id.btnPause);
        btnStop=findViewById(R.id.btnStop);
        spnMemories=findViewById(R.id.spnMemory);
        imgMemory=findViewById(R.id.imgMemory);
        txtNotes=findViewById(R.id.txtMemNotes);
        AppPreference appPreferences = new AppPreference(this);
        MemoryDatabaseHelper dbHelper = new MemoryDatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("TripBuddyPrefs", MODE_PRIVATE);
        int userId = prefs.getInt("loggedInUserId", -1);
        List<Memory> memoryList = dbHelper.getMemoriesForUser(userId);

        if (memoryList.isEmpty()) {
            Toast.makeText(this, "No memories yet. Create one first.", Toast.LENGTH_LONG).show();
            spnMemories.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new ArrayList<>()));
            // Optionally disable controls
            btnPlay.setEnabled(false);
            btnPause.setEnabled(false);
            btnStop.setEnabled(false);
            return;
        }



        if (userId == -1) {
            Toast.makeText(this, "No logged in user found!", Toast.LENGTH_SHORT).show();
            return;
        }


    Toast.makeText(this, "memory count: " + memoryList.size(), Toast.LENGTH_LONG).show();
    List<String> memoryNames = new ArrayList<>();
    for (Memory memory : memoryList) {
        memoryNames.add(memory.getTitle()); // or getName()
    }

    ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
            Memories.this,
            android.R.layout.simple_spinner_item,
            memoryNames
    );

    spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
    spnMemories.setAdapter(spinnerAdapter);


        spnMemories.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            boolean isFirstSelection = true; // track if first load
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {


                if (isFirstSelection) { isFirstSelection = false; return; }
                if (pos < 0 || pos >= memoryList.size()) return; // safety

                Memory selectedMemory = memoryList.get(pos);

                // Notes
                txtNotes.setText(selectedMemory.getNote() != null ? selectedMemory.getNote() : "");

                // Image
                try {
                    String imgPath = selectedMemory.getImagePath();
                    if (imgPath != null && !imgPath.isEmpty()) {
                        Uri uri = Uri.parse(imgPath);
                        InputStream inputStream = getContentResolver().openInputStream(uri);
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                        imgMemory.setImageBitmap(bitmap);
                        imgMemory.setVisibility(View.VISIBLE);
                        if (inputStream != null) inputStream.close();
                    } else {
                        imgMemory.setVisibility(View.INVISIBLE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    imgMemory.setVisibility(View.INVISIBLE);
                    Toast.makeText(Memories.this, "Failed to load image", Toast.LENGTH_SHORT).show();
                }
                // Prepare MediaPlayer
                try {
                     audioPath = selectedMemory.getAudioPath();
                    if (mediaPlayer != null) { mediaPlayer.stop(); mediaPlayer.release();  mediaPlayer = null; }

                    if (audioPath != null && !audioPath.isEmpty()) {
                        Uri audioUri = Uri.parse(audioPath);
                        mediaPlayer = MediaPlayer.create(Memories.this, audioUri);
                        if (mediaPlayer == null) {
                            Toast.makeText(Memories.this, "Unable to play audio", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(Memories.this, "No audio for this memory", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(Memories.this, "Error loading audio", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                Toast.makeText(Memories.this, "Please select a memory", Toast.LENGTH_SHORT).show();
            }

        });

        btnMemToGallery=findViewById(R.id.btnCreateMemToGallery);

        btnPlay.setOnClickListener(v -> {
            if (appPreferences.isMusicAllowed()) {
                MusicManager.play(this, Uri.parse(audioPath), true);
            } else {
                MusicManager.stop();
            }
        });

        btnPause.setOnClickListener(v -> {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) mediaPlayer.pause();
        });
        btnStop.setOnClickListener(v -> {
            if (mediaPlayer != null) {
                mediaPlayer.release();
                mediaPlayer = null;
            }
        });






        btnMemToGallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Memories.this, Gallery.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }

    }

}