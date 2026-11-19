package com.example.kabiling;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MAINFEATURE extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_feature);

        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        ImageView imgFeatureLogo = findViewById(R.id.imgFeatureLogo);
        TextView tvHomeDashboard = findViewById(R.id.tvHomeDashboard);
        TextView tvProfile = findViewById(R.id.tvProfile);

        View.OnClickListener goHome = v -> {
            Intent intent = new Intent(MAINFEATURE.this, DASHBOARD.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        };

        if (imgFeatureLogo != null) imgFeatureLogo.setOnClickListener(goHome);
        if (tvHomeDashboard != null) tvHomeDashboard.setOnClickListener(goHome);

        if (tvProfile != null) {
            tvProfile.setOnClickListener(v -> Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show());
        }

        String categoryName = getIntent().getStringExtra("CATEGORY_NAME");
        if (categoryName != null && !categoryName.isEmpty()) {
            Toast.makeText(this, "Showing items for: " + categoryName, Toast.LENGTH_SHORT).show();
        }
    }
}
