package com.example.itmba2_b33project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.itmba2_b33project.models.User;
import com.example.itmba2_b33project.utils.MemoryDatabaseHelper;

public class Login extends AppCompatActivity {
private Button btnLoginAction,btnLoginRegister;
    private EditText edtEmail, edtPassword;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        btnLoginAction=findViewById(R.id.btnLogin);
        btnLoginRegister=findViewById(R.id.btnLoginRegister);
        edtPassword=findViewById(R.id.edtLoginPassword);
        edtEmail=findViewById(R.id.edtLoginEmail);
        btnLoginAction.setOnClickListener(new View.OnClickListener() {
                                              @Override
                                              public void onClick(View v) {
                                                  String email = edtEmail.getText().toString().trim();
                                                  String password = edtPassword.getText().toString();

                                                  if (email.isEmpty() || password.isEmpty()) {
                                                      Toast.makeText(Login.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                                                      return;
                                                  }

                                                  MemoryDatabaseHelper dbHelper = new MemoryDatabaseHelper(Login.this);
                                                  User user = dbHelper.getUserByLogin(email,password);

                                                  if (user != null && user.getPassword().equals(password)) {
                                                      SharedPreferences prefs = getSharedPreferences("TripBuddyPrefs", MODE_PRIVATE);
                                                      SharedPreferences.Editor editor = prefs.edit();

                                                      editor.putBoolean("isLoggedIn", true);
                                                      editor.putInt("loggedInUserId", user.getID());
                                                      editor.apply();

                                                      Intent intent = new Intent(Login.this, ActivityDashboard.class);
                                                      startActivity(intent);
                                                      overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                                                      finish();
                                                  } else {
                                                      Toast.makeText(Login.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                                                  }
                                              }
                                          });

        btnLoginRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Login.this, Registration.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            }
        });
    }

    }
