package com.example.kabiling;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;

public class create_account extends AppCompatActivity {

    private EditText etFullName, etEmail,
            etPassword, etConfirmPassword;

    private Button btnCreateAccount;
    private TextView tvBackToLogin;
    private FirebaseAuth mAuth;
    private String userType = "STUDENT";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        // Connect to Create Account XML
        setContentView(R.layout.activity_create_account);

        if (getIntent() != null && getIntent().hasExtra("USER_TYPE")) {
            userType = getIntent().getStringExtra("USER_TYPE");
        }

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Window Insets
        View mainView = findViewById(R.id.main);

        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {

                Insets systemBars = insets.getInsets(
                        WindowInsetsCompat.Type.systemBars()
                );

                v.setPadding(
                        systemBars.left,
                        systemBars.top,
                        systemBars.right,
                        systemBars.bottom
                );

                return insets;
            });
        }

        // Initialize input fields
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        // Initialize buttons and links
        btnCreateAccount = findViewById(R.id.btnCreateAccount);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        // CREATE ACCOUNT BUTTON
        btnCreateAccount.setOnClickListener(v -> {

            String fullName = etFullName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();
            String confirmPassword = etConfirmPassword.getText().toString();

            // Check empty fields
            if (fullName.isEmpty() ||
                    email.isEmpty() ||
                    password.isEmpty() ||
                    confirmPassword.isEmpty()) {

                Toast.makeText(
                        create_account.this,
                        "Please complete all fields.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Check valid email
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

                etEmail.setError("Enter a valid email address");
                return;
            }

            // Check password length
            if (password.length() < 6) {

                etPassword.setError("Password must be at least 6 characters");
                return;
            }

            // Check password match
            if (!password.equals(confirmPassword)) {

                etConfirmPassword.setError("Passwords do not match");

                Toast.makeText(
                        create_account.this,
                        "Password confirmation does not match.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Create account with Firebase Auth
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(
                                    create_account.this,
                                    "Account created successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            Intent intent;
                            if ("ADMIN".equals(userType)) {
                                intent = new Intent(create_account.this, Admin_dashboard.class);
                            } else {
                                intent = new Intent(create_account.this, DASHBOARD.class);
                            }
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            String errorMessage = task.getException() != null ? task.getException().getMessage() : "Registration failed.";
                            Toast.makeText(
                                    create_account.this,
                                    "Error: " + errorMessage,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    });

        });

        // ALREADY HAVE AN ACCOUNT? LOG IN
        tvBackToLogin.setOnClickListener(v -> {

            Intent intent = new Intent(
                    create_account.this,
                    LOGIN.class
            );
            intent.putExtra("USER_TYPE", userType);
            startActivity(intent);

            // Close Create Account screen
            finish();
        });

    }
}
