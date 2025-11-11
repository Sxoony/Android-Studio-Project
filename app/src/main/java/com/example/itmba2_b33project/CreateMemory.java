package com.example.itmba2_b33project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.itmba2_b33project.models.Memory;
import com.example.itmba2_b33project.models.Trip;
import com.example.itmba2_b33project.utils.MemoryDatabaseHelper;

import java.util.List;

public class CreateMemory extends AppCompatActivity {

    private Button btnCreateMemoryNav, btnPickAudio, btnPickImage;
    private EditText etTitle, eNote;

    private static final int PICK_AUDIO_REQUEST = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    private String selectedAudioPath = null;  // Store picked audio file URI
    private String selectedImagePath = null;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_memory);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        SharedPreferences prefs = getSharedPreferences("TripBuddyPrefs", MODE_PRIVATE);
        int userId = prefs.getInt("loggedInUserId", -1);
        // Find views
        etTitle = findViewById(R.id.edtCreateMemoryTitle);
eNote=findViewById(R.id.edtMemoryNote);
        btnCreateMemoryNav = findViewById(R.id.btnCreateMemory);
        btnPickAudio = findViewById(R.id.btnPickAudio);
        btnPickImage=findViewById(R.id.btnCreateMemoryUploadImage);
        // Pick audio button
        btnPickAudio.setOnClickListener(v -> openAudioPicker());
        btnPickImage.setOnClickListener(v -> openImagePicker());

        // Save memory button
        btnCreateMemoryNav.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String note = eNote.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            MemoryDatabaseHelper dbHelper = new MemoryDatabaseHelper(CreateMemory.this);
            if (userId != -1) {
                Memory memory = new Memory(title, note, selectedImagePath, selectedAudioPath, userId);
                long id = dbHelper.addMemory(memory);
                if(id != -1){
                    Toast.makeText(this, "Memory saved!", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Memory failed to save.", Toast.LENGTH_SHORT).show();
                }
            }else{
                Toast.makeText(this, "User details not found.", Toast.LENGTH_SHORT).show();
            }










            Intent intent = new Intent(CreateMemory.this, Memories.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_AUDIO_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri audioUri = data.getData();

            if (audioUri != null) {
                // Persist permission
                getContentResolver().takePersistableUriPermission(
                        audioUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                );

                selectedAudioPath = audioUri.toString(); // Save to memory later

                Toast.makeText(this, "Audio selected!", Toast.LENGTH_SHORT).show();
            }
        }
        if (requestCode == REQUEST_IMAGE_PICK && resultCode == RESULT_OK && data != null) {
            Uri selectedImageUri = data.getData();
            if (selectedImageUri != null) {
                // Persist permission
                getContentResolver().takePersistableUriPermission(
                        selectedImageUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                );
                selectedImagePath = selectedImageUri.toString();
                Toast.makeText(this, "Image selected!", Toast.LENGTH_SHORT).show();
            }



    }
    }
    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }

    private void openAudioPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("audio/*");   // Only audio files
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, PICK_AUDIO_REQUEST);
    }

}
