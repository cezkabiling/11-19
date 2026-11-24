
package com.example.kabiling;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MAINFEATURE extends AppCompatActivity {

    private FirebaseFirestore db;

    private LinearLayout recentClaimsContainer;
    private LinearLayout weeklyActivityContainer;

    private final String[] weekdays = {
            "Monday",
            "Tuesday",
            "Wednesday",
            "Thursday",
            "Friday"
    };

    private final Map<String, Integer> dailyCounts =
            new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_feature);

        View mainView = findViewById(R.id.main);

        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(
                    mainView, (v, insets) -> {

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

        db = FirebaseFirestore.getInstance();

        recentClaimsContainer =
                findViewById(R.id.recentClaimsContainer);

        weeklyActivityContainer =
                findViewById(R.id.weeklyActivityContainer);

        // HOME BUTTON
        ImageView imgFeatureLogo =
                findViewById(R.id.imgFeatureLogo);

        TextView tvHomeDashboard =
                findViewById(R.id.tvHomeDashboard);

        TextView tvProfile =
                findViewById(R.id.tvProfile);

        View.OnClickListener goHome = v -> {

            Intent intent = new Intent(
                    MAINFEATURE.this,
                    DASHBOARD.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
            finish();
        };

        if (imgFeatureLogo != null) {
            imgFeatureLogo.setOnClickListener(goHome);
        }

        if (tvHomeDashboard != null) {
            tvHomeDashboard.setOnClickListener(goHome);
        }

        if (tvProfile != null) {
            tvProfile.setOnClickListener(v ->
                    Toast.makeText(
                            MAINFEATURE.this,
                            "Profile clicked",
                            Toast.LENGTH_SHORT
                    ).show()
            );
        }
    }

    // =========================================
    // REFRESH FIREBASE DATA
    // =========================================

    @Override
    protected void onResume() {
        super.onResume();

        if (db != null) {
            loadRecentClaims();
            loadWeeklyActivity();
        }
    }

    // =========================================
    // LOAD RECENT CLAIMS
    // =========================================

    private void loadRecentClaims() {

        recentClaimsContainer.removeAllViews();

        db.collection("claims")
                .orderBy(
                        "createdAt",
                        Query.Direction.DESCENDING
                )
                .limit(4)
                .get()
                .addOnSuccessListener(snapshot -> {

                    recentClaimsContainer.removeAllViews();

                    if (snapshot.isEmpty()) {
                        addEmptyMessage("No recent claims yet.");
                        return;
                    }

                    for (QueryDocumentSnapshot document : snapshot) {

                        String userName =
                                document.getString("userName");

                        String itemName =
                                document.getString("itemName");

                        String status =
                                document.getString("status");

                        Timestamp timestamp =
                                document.getTimestamp("createdAt");

                        final String finalUserName =
                                userName == null ? "Unknown User" : userName;

                        final String finalItemName =
                                itemName == null ? "Unknown Item" : itemName;

                        final String finalStatus =
                                status == null ? "Pending" : status;

                        final String claimId = document.getId();

                        String date = "Date unavailable";

                        if (timestamp != null) {
                            date = new SimpleDateFormat(
                                    "MMM dd, yyyy",
                                    Locale.getDefault()
                            ).format(timestamp.toDate());
                        }

                        addClaimRow(
                                finalUserName,
                                finalItemName,
                                finalStatus,
                                date,
                                claimId
                        );
                    }
                })
                .addOnFailureListener(e -> {

                    addEmptyMessage("Unable to load claims.");

                    Toast.makeText(
                            this,
                            "Firebase error: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // =========================================
    // DISPLAY CLAIM ROW
    // =========================================

    private void addClaimRow(
            String userName,
            String itemName,
            String status,
            String date,
            String claimId) {

        LinearLayout row = new LinearLayout(this);

        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(8), dp(10), dp(8), dp(10));

        // STATUS CIRCLE

        View statusDot = new View(this);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(getStatusColor(status));

        statusDot.setBackground(circle);

        LinearLayout.LayoutParams dotParams =
                new LinearLayout.LayoutParams(
                        dp(17),
                        dp(17)
                );

        dotParams.setMargins(0, 0, dp(10), 0);

        row.addView(statusDot, dotParams);

        // USER DETAILS

        LinearLayout userLayout = new LinearLayout(this);

        userLayout.setOrientation(LinearLayout.VERTICAL);

        TextView userText = new TextView(this);

        userText.setText(userName);
        userText.setTextColor(Color.BLACK);
        userText.setTextSize(12);
        userText.setTypeface(null, Typeface.BOLD);

        TextView dateText = new TextView(this);

        dateText.setText(status + " | Submitted: " + date);
        dateText.setTextColor(Color.GRAY);
        dateText.setTextSize(9);

        userLayout.addView(userText);
        userLayout.addView(dateText);

        LinearLayout.LayoutParams userParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1.2f
                );

        row.addView(userLayout, userParams);

        // ITEM NAME

        TextView itemText = new TextView(this);

        itemText.setText(itemName);
        itemText.setTextColor(Color.DKGRAY);
        itemText.setTextSize(11);

        LinearLayout.LayoutParams itemParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                );

        row.addView(itemText, itemParams);

        // CLICKABLE ROW

        row.setClickable(true);
        row.setFocusable(true);

        row.setBackgroundResource(
                android.R.drawable.list_selector_background
        );

        row.setOnClickListener(v -> {

            Toast.makeText(
                    MAINFEATURE.this,
                    "Claim: " + itemName +
                            "\nUser: " + userName +
                            "\nStatus: " + status +
                            "\nID: " + claimId,
                    Toast.LENGTH_LONG
            ).show();
        });

        recentClaimsContainer.addView(row);

        // DIVIDER

        View divider = new View(this);

        divider.setBackgroundColor(
                Color.parseColor("#DDDDDD")
        );

        recentClaimsContainer.addView(
                divider,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(1)
                )
        );
    }

    // =========================================
    // STATUS INDICATOR COLORS
    // =========================================

    private int getStatusColor(String status) {

        if (status == null) {
            return Color.GRAY;
        }

        switch (status.toLowerCase(Locale.ROOT)) {

            case "approved":
            case "completed":
            case "claimed":
                return Color.rgb(130, 200, 0);

            case "rejected":
            case "cancelled":
                return Color.RED;

            case "pending":
                return Color.rgb(255, 140, 0);

            default:
                return Color.GRAY;
        }
    }

    // =========================================
    // LOAD WEEKLY ACTIVITY
    // =========================================

    private void loadWeeklyActivity() {

        weeklyActivityContainer.removeAllViews();

        for (String day : weekdays) {
            dailyCounts.put(day, 0);
        }

        Calendar startCalendar = Calendar.getInstance();

        startCalendar.setFirstDayOfWeek(Calendar.MONDAY);

        int difference =
                (startCalendar.get(Calendar.DAY_OF_WEEK)
                        - Calendar.MONDAY + 7) % 7;

        startCalendar.add(Calendar.DAY_OF_MONTH, -difference);

        startCalendar.set(Calendar.HOUR_OF_DAY, 0);
        startCalendar.set(Calendar.MINUTE, 0);
        startCalendar.set(Calendar.SECOND, 0);
        startCalendar.set(Calendar.MILLISECOND, 0);

        Calendar endCalendar =
                (Calendar) startCalendar.clone();

        endCalendar.add(Calendar.DAY_OF_MONTH, 7);

        Date startDate = startCalendar.getTime();
        Date endDate = endCalendar.getTime();

        db.collection("claims")
                .whereGreaterThanOrEqualTo(
                        "createdAt",
                        new Timestamp(startDate)
                )
                .whereLessThan(
                        "createdAt",
                        new Timestamp(endDate)
                )
                .get()
                .addOnSuccessListener(snapshot -> {

                    for (QueryDocumentSnapshot document : snapshot) {

                        Timestamp timestamp =
                                document.getTimestamp("createdAt");

                        if (timestamp != null) {

                            Calendar claimCalendar =
                                    Calendar.getInstance();

                            claimCalendar.setTime(
                                    timestamp.toDate()
                            );

                            String day = new SimpleDateFormat(
                                    "EEEE",
                                    Locale.ENGLISH
                            ).format(claimCalendar.getTime());

                            Integer currentCount = dailyCounts.get(day);
                            if (currentCount != null) {
                                dailyCounts.put(day, currentCount + 1);
                            }
                        }
                    }

                    int maxCount = 1;

                    for (int count : dailyCounts.values()) {
                        maxCount = Math.max(maxCount, count);
                    }

                    for (String day : weekdays) {

                        addActivityRow(
                                day,
                                dailyCounts.get(day),
                                maxCount
                        );
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Activity loading failed: " +
                                    e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // =========================================
    // CREATE ACTIVITY BAR
    // =========================================

    private void addActivityRow(
            String day,
            int count,
            int maxCount) {

        LinearLayout row = new LinearLayout(this);

        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));

        TextView dayText = new TextView(this);

        dayText.setText(day);
        dayText.setTextColor(Color.GRAY);
        dayText.setTextSize(11);

        LinearLayout.LayoutParams dayParams =
                new LinearLayout.LayoutParams(
                        dp(80),
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        row.addView(dayText, dayParams);

        LinearLayout barLayout = new LinearLayout(this);

        barLayout.setOrientation(LinearLayout.VERTICAL);

        ProgressBar bar = new ProgressBar(
                this,
                null,
                android.R.attr.progressBarStyleHorizontal
        );

        bar.setMax(maxCount);
        bar.setProgress(count);

        bar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.parseColor("#5C7CE5")
                )
        );

        bar.setProgressBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.parseColor("#E0E0E0")
                )
        );

        barLayout.addView(
                bar,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(7)
                )
        );

        TextView countText = new TextView(this);

        countText.setText(count + " claims");
        countText.setTextColor(Color.GRAY);
        countText.setTextSize(9);

        barLayout.addView(countText);

        LinearLayout.LayoutParams barParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                );

        row.addView(barLayout, barParams);

        weeklyActivityContainer.addView(row);
    }

    // =========================================
    // EMPTY MESSAGE
    // =========================================

    private void addEmptyMessage(String message) {

        TextView text = new TextView(this);

        text.setText(message);
        text.setTextColor(Color.GRAY);
        text.setTextSize(12);
        text.setGravity(Gravity.CENTER);

        text.setPadding(
                dp(10), dp(20), dp(10), dp(20)
        );

        recentClaimsContainer.addView(text);
    }

    // =========================================
    // DP CONVERSION
    // =========================================

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }
}
