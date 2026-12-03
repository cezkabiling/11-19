package com.example.kabiling;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Admin_dashboard extends AppCompatActivity {

    private EditText etSearchItem;
    private View btnSearch;
    private TextView btnAddLostItem;
    private Button btnDraft;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_admin_dashboard);

        // INITIALIZE VIEWS
        etSearchItem = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnAddLostItem = findViewById(R.id.btnAddLostItem);
        btnDraft = findViewById(R.id.btnDraft);

        // ADD LOST ITEM BUTTON
        if (btnAddLostItem != null) {
            btnAddLostItem.setOnClickListener(v -> {
                Intent intent = new Intent(
                        Admin_dashboard.this,
                        lost_item_description.class
                );
                startActivity(intent);
            });
        }

        // DRAFT BUTTON
        if (btnDraft != null) {
            btnDraft.setOnClickListener(v -> {
                Intent intent = new Intent(
                        Admin_dashboard.this,
                        lost_item_description.class
                );
                intent.putExtra("OPEN_DRAFT", true);
                startActivity(intent);
            });
        }

        // SEARCH BUTTON
        if (btnSearch != null) {
            btnSearch.setOnClickListener(v -> searchItem());
        }

        // SEARCH USING KEYBOARD
        if (etSearchItem != null) {
            etSearchItem.setOnEditorActionListener(
                    (textView, actionId, event) -> {
                        if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                            searchItem();
                            return true;
                        }
                        return false;
                    }
            );
        }

        // ITEM CATEGORIES
        setupCategory(R.id.cardJackets, "Jackets");
        setupCategory(R.id.cardWallets, "Wallets");
        setupCategory(R.id.cardElectronics, "Electronics");
        setupCategory(R.id.cardHandTowels, "Hand towels");
        setupCategory(R.id.cardTumbler, "Tumbler");
        setupCategory(R.id.cardMakeup, "Makeup");
        setupCategory(R.id.cardUmbrella, "Umbrella");
        setupCategory(R.id.cardAccessories, "Accessories");

        // NOTIFICATIONS
        View tvNotifications = findViewById(R.id.tvNotifications);
        if (tvNotifications != null) {
            tvNotifications.setOnClickListener(v -> {
                Toast.makeText(
                        Admin_dashboard.this,
                        "Notifications clicked",
                        Toast.LENGTH_SHORT
                ).show();
            });
        }

        // HELP
        View tvHelp = findViewById(R.id.tvHelp);
        if (tvHelp != null) {
            tvHelp.setOnClickListener(v -> {
                Toast.makeText(
                        Admin_dashboard.this,
                        "Please contact the school administrator for help.",
                        Toast.LENGTH_SHORT
                ).show();
            });
        }
    }

    // CATEGORY NAVIGATION
    private void setupCategory(int viewId, String categoryName) {
        View category = findViewById(viewId);
        if (category != null) {
            category.setOnClickListener(v -> {
                Intent intent = new Intent(
                        Admin_dashboard.this,
                        MAINFEATURE.class
                );
                intent.putExtra("CATEGORY_NAME", categoryName);
                startActivity(intent);
            });
        }
    }

    // SEARCH FUNCTION
    private void searchItem() {
        if (etSearchItem == null) return;

        String query = etSearchItem.getText()
                .toString()
                .trim();

        if (query.isEmpty()) {
            etSearchItem.setError("Please enter an item name");
            return;
        }

        Intent intent = new Intent(
                Admin_dashboard.this,
                MAINFEATURE.class
        );

        intent.putExtra("SEARCH_QUERY", query);

        startActivity(intent);
    }
}
