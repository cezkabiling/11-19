package com.example.kabiling;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class Adminoruser extends AppCompatActivity {

    private CardView cardAdmin, cardStudent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adminoruser);

        cardAdmin = findViewById(R.id.cardAdmin);
        cardStudent = findViewById(R.id.cardStudent);

        // ADMIN BUTTON
        cardAdmin.setOnClickListener(v -> {
            Intent intent = new Intent(Adminoruser.this, LOGIN.class);
            intent.putExtra("USER_TYPE", "ADMIN");
            startActivity(intent);
        });

        // STUDENT BUTTON
        cardStudent.setOnClickListener(v -> {
            Intent intent = new Intent(Adminoruser.this, LOGIN.class);
            intent.putExtra("USER_TYPE", "STUDENT");
            startActivity(intent);
        });
    }
}
