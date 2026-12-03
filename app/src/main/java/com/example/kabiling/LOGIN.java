package com.example.kabiling;

import android.content.Intent;
import android.os.Bundle;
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
import com.google.firebase.auth.FirebaseAuthException;

public class LOGIN extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvForgotPassword, tvRegister;

    private FirebaseAuth mAuth;
    private String userType = "STUDENT";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        if (getIntent() != null && getIntent().hasExtra("USER_TYPE")) {
            userType = getIntent().getStringExtra("USER_TYPE");
        }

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

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();

        // Initialize XML views
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvRegister = findViewById(R.id.tvRegister);

        // Login button
        btnLogin.setOnClickListener(v -> loginUser());

        // FORGOT PASSWORD - GO TO CREATE ACCOUNT
        tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LOGIN.this,
                    create_account.class
            );
            intent.putExtra("USER_TYPE", userType);
            startActivity(intent);
        });

        // REGISTER - GO TO CREATE ACCOUNT
        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LOGIN.this,
                    create_account.class
            );
            intent.putExtra("USER_TYPE", userType);
            startActivity(intent);
        });
    }

    private void loginUser() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty()) {
            etEmail.setError("Please enter your Gmail");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Please enter your password");
            etPassword.requestFocus();
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    btnLogin.setEnabled(true);
                    btnLogin.setText("Log In");

                    if (task.isSuccessful()) {

                        Toast.makeText(
                                LOGIN.this,
                                "Login successful!",
                                Toast.LENGTH_SHORT
                        ).show();

                        Intent intent;
                        if ("ADMIN".equals(userType)) {
                            intent = new Intent(LOGIN.this, Admin_dashboard.class);
                        } else {
                            intent = new Intent(LOGIN.this, DASHBOARD.class);
                        }

                        startActivity(intent);
                        finish();

                    } else {

                        String errorCode = "";

                        if (task.getException() instanceof FirebaseAuthException) {
                            errorCode = ((FirebaseAuthException)
                                    task.getException()).getErrorCode();
                        }

                        switch (errorCode) {

                            case "ERROR_USER_NOT_FOUND":
                                etEmail.setError("Gmail is not registered");
                                etEmail.requestFocus();

                                Toast.makeText(
                                        LOGIN.this,
                                        "This Gmail account does not exist.",
                                        Toast.LENGTH_LONG
                                ).show();
                                break;

                            case "ERROR_WRONG_PASSWORD":
                                etPassword.setError("Incorrect password");
                                etPassword.requestFocus();

                                Toast.makeText(
                                        LOGIN.this,
                                        "Your password is incorrect.",
                                        Toast.LENGTH_LONG
                                ).show();
                                break;

                            case "ERROR_INVALID_EMAIL":
                                etEmail.setError("Invalid Gmail address");
                                etEmail.requestFocus();

                                Toast.makeText(
                                        LOGIN.this,
                                        "Please enter a valid email address.",
                                        Toast.LENGTH_LONG
                                ).show();
                                break;

                            case "ERROR_INVALID_CREDENTIAL":
                                etPassword.setError("Incorrect login details");

                                Toast.makeText(
                                        LOGIN.this,
                                        "Gmail or password is incorrect. Please try again.",
                                        Toast.LENGTH_LONG
                                ).show();
                                break;

                            default:
                                Toast.makeText(
                                        LOGIN.this,
                                        "Login failed. Check your internet connection and try again.",
                                        Toast.LENGTH_LONG
                                ).show();
                                break;
                        }
                    }
                });
    }
}
