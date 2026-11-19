
package com.example.kabiling;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DASHBOARD extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        // WINDOW INSETS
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

        // HEADER ELEMENTS
        ImageView imgHeaderLogo = findViewById(R.id.imgHeaderLogo);
        TextView tvSchoolTitle = findViewById(R.id.tvSchoolTitle);
        TextView tvNotifications = findViewById(R.id.tvNotifications);
        TextView tvHelp = findViewById(R.id.tvHelp);
        TextView tvEnglish = findViewById(R.id.tvEnglish);

        if (imgHeaderLogo != null) {
            imgHeaderLogo.setOnClickListener(v ->
                    Toast.makeText(this,
                            "Manila Cathedral School",
                            Toast.LENGTH_SHORT).show()
            );
        }

        if (tvSchoolTitle != null) {
            tvSchoolTitle.setOnClickListener(v ->
                    Toast.makeText(this,
                            "Manila Cathedral School",
                            Toast.LENGTH_SHORT).show()
            );
        }

        if (tvNotifications != null) {
            tvNotifications.setOnClickListener(v ->
                    Toast.makeText(this,
                            "Notifications clicked",
                            Toast.LENGTH_SHORT).show()
            );
        }

        if (tvHelp != null) {
            tvHelp.setOnClickListener(v ->
                    Toast.makeText(this,
                            "Help clicked",
                            Toast.LENGTH_SHORT).show()
            );
        }

        if (tvEnglish != null) {
            tvEnglish.setOnClickListener(v ->
                    Toast.makeText(this,
                            "Language: English",
                            Toast.LENGTH_SHORT).show()
            );
        }

        // =====================================
        // LOST ITEM DESCRIPTION NAVIGATION
        // =====================================

        TextView tvLostItemHeading =
                findViewById(R.id.tvLostItemHeading);

        if (tvLostItemHeading != null) {
            tvLostItemHeading.setOnClickListener(v -> {

                Intent intent = new Intent(
                        DASHBOARD.this,
                        lost_item_description.class
                );

                startActivity(intent);
            });
        }

        // =====================================
        // DRAFT BUTTON
        // =====================================

        Button btnDraft = findViewById(R.id.btnDraft);

        if (btnDraft != null) {
            btnDraft.setOnClickListener(v -> {

                Intent intent = new Intent(
                        DASHBOARD.this,
                        lost_item_description.class
                );

                intent.putExtra("OPEN_DRAFT", true);

                startActivity(intent);
            });
        }

        // =====================================
        // SEARCH SECTION
        // =====================================

        EditText etSearch = findViewById(R.id.etSearch);
        ImageView btnSearch = findViewById(R.id.btnSearch);

        if (btnSearch != null) {
            btnSearch.setOnClickListener(v -> {

                String query = etSearch != null
                        ? etSearch.getText().toString().trim()
                        : "";

                if (query.isEmpty()) {

                    Toast.makeText(this,
                            "Please enter a search term",
                            Toast.LENGTH_SHORT).show();

                } else {

                    Toast.makeText(this,
                            "Searching for: " + query,
                            Toast.LENGTH_SHORT).show();
                }
            });
        }

        // =====================================
        // SEARCH TAGS / SUGGESTIONS
        // =====================================

        TextView tagJisulife = findViewById(R.id.tagJisulife);
        TextView tagPabango = findViewById(R.id.tagPabango);
        TextView tagJujutsuKeychain =
                findViewById(R.id.tagJujutsuKeychain);
        TextView tagBagPin = findViewById(R.id.tagBagPin);
        TextView tagHandkerchief =
                findViewById(R.id.tagHandkerchief);

        View.OnClickListener tagClickListener = v -> {

            if (v instanceof TextView) {

                String tagText =
                        ((TextView) v).getText().toString();

                if (etSearch != null) {
                    etSearch.setText(tagText);
                }

                Toast.makeText(this,
                        "Selected tag: " + tagText,
                        Toast.LENGTH_SHORT).show();
            }
        };

        if (tagJisulife != null) {
            tagJisulife.setOnClickListener(tagClickListener);
        }

        if (tagPabango != null) {
            tagPabango.setOnClickListener(tagClickListener);
        }

        if (tagJujutsuKeychain != null) {
            tagJujutsuKeychain.setOnClickListener(tagClickListener);
        }

        if (tagBagPin != null) {
            tagBagPin.setOnClickListener(tagClickListener);
        }

        if (tagHandkerchief != null) {
            tagHandkerchief.setOnClickListener(tagClickListener);
        }

        // =====================================
        // PROMOTIONAL BANNERS
        // =====================================

        CardView cardBannerJhs =
                findViewById(R.id.cardBannerJhs);

        CardView cardBannerEnrollment =
                findViewById(R.id.cardBannerEnrollment);

        if (cardBannerJhs != null) {
            cardBannerJhs.setOnClickListener(v -> {

                Toast.makeText(this,
                        "Junior High School Admissions",
                        Toast.LENGTH_SHORT).show();
            });
        }

        if (cardBannerEnrollment != null) {
            cardBannerEnrollment.setOnClickListener(v -> {

                Toast.makeText(this,
                        "Enrollment / Admission Open",
                        Toast.LENGTH_SHORT).show();
            });
        }

        // =====================================
        // CATEGORY CARDS
        // =====================================

        int[] categoryCardIds = {
                R.id.cardJackets,
                R.id.cardWallets,
                R.id.cardElectronics,
                R.id.cardHandTowels,
                R.id.cardTumbler,
                R.id.cardMakeup,
                R.id.cardUmbrella,
                R.id.cardAccessories
        };

        String[] categoryNames = {
                "Jackets",
                "Wallets",
                "Electronics",
                "Hand towels",
                "Tumbler",
                "Makeup",
                "Umbrella",
                "Accessories"
        };

        for (int i = 0; i < categoryCardIds.length; i++) {

            CardView card = findViewById(categoryCardIds[i]);

            if (card != null) {

                final String categoryName = categoryNames[i];

                card.setOnClickListener(v -> {

                    Toast.makeText(this,
                            categoryName + " selected",
                            Toast.LENGTH_SHORT).show();
                });
            }
        }
    }
}
