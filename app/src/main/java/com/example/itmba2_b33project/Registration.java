package com.example.itmba2_b33project;

import android.content.Intent;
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

public class Registration extends AppCompatActivity {
private Button btnRegisterAction,btnLoginAction;
private EditText edtName,edtEmail,edtPass;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registration);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        btnRegisterAction=findViewById(R.id.btnRegister);
        btnLoginAction=findViewById(R.id.btnRegisterLogin);
        edtName=findViewById(R.id.edtRegisterName);
        edtEmail=findViewById(R.id.edtRegisterEmail);
        edtPass=findViewById(R.id.edtRegisterPassword);
        btnRegisterAction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String fullName=edtName.getText().toString().trim();
                String email=edtEmail.getText().toString().trim();
                String pass=edtPass.getText().toString().trim();
                if (!User.isValidFullName(fullName)) {
                    edtName.setError("Enter a valid name (letters only)");
                    return;
                }
                if (!User.isValidEmail(email)) {
                    edtEmail.setError("Enter a valid email");
                    return;
                }
                if (!User.isValidPassword(pass)) {
                    edtPass.setError("Password must be at least 6 characters");
                    return;
                }

                long userId;
                try (MemoryDatabaseHelper dbHelper = new MemoryDatabaseHelper(Registration.this)) {


                    userId = dbHelper.addUser(new User(0, fullName, email, pass));


                    Toast.makeText(Registration.this, "Registration successful", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(Registration.this, Login.class);
                    startActivity(intent);
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    finish();
                } catch (Exception e){
                    Toast.makeText(Registration.this, String.valueOf(e), Toast.LENGTH_LONG).show();
                }

            }
        });
        btnLoginAction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Registration.this,Login.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

            }
        });

    }
}