package com.example.kabiling;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class lost_item_description extends AppCompatActivity {

    // IMAGE UPLOAD
    private FrameLayout btnUploadImage;
    private ImageView imgLostItem;
    private TextView tvUploadImage;

    // INPUT FIELDS
    private EditText etProductName;
    private EditText etProductDescription;

    // BUTTONS
    private Button btnCancel;
    private Button btnSaveDraft;
    private Button btnPublish;

    // SELECTED IMAGE
    private Uri selectedImageUri;

    // IMAGE PICKER
    private ActivityResultLauncher<String[]> imagePickerLauncher;

    // SHARED PREFERENCES
    private SharedPreferences draftPreferences;

    // FIREBASE
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private static final String PREF_NAME = "KABILING_DRAFT";

    private static final String KEY_PRODUCT_NAME = "product_name";
    private static final String KEY_PRODUCT_DESCRIPTION = "product_description";
    private static final String KEY_IMAGE_URI = "image_uri";
    private static final String KEY_DRAFT_EXISTS = "draft_exists";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lost_item_description);

        // INITIALIZE FIREBASE
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // INITIALIZE SHARED PREFERENCES
        draftPreferences = getSharedPreferences(
                PREF_NAME,
                MODE_PRIVATE
        );

        // CONNECT XML COMPONENTS
        btnUploadImage = findViewById(R.id.btnUploadImage);
        imgLostItem = findViewById(R.id.imgLostItem);
        tvUploadImage = findViewById(R.id.tvUploadImage);

        etProductName = findViewById(R.id.etProductName);
        etProductDescription = findViewById(R.id.etProductDescription);

        btnCancel = findViewById(R.id.btnCancel);
        btnSaveDraft = findViewById(R.id.btnSaveDraft);
        btnPublish = findViewById(R.id.btnPublish);

        // INITIALIZE IMAGE PICKER
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {

                    if (uri != null) {

                        try {

                            // SAVE PERMISSION TO ACCESS IMAGE
                            getContentResolver().takePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );

                            selectedImageUri = uri;

                            // DISPLAY SELECTED IMAGE
                            imgLostItem.setImageURI(selectedImageUri);

                            imgLostItem.setScaleType(
                                    ImageView.ScaleType.CENTER_CROP
                            );

                            // HIDE ADD IMAGE TEXT
                            if (tvUploadImage != null) {
                                tvUploadImage.setVisibility(View.GONE);
                            }

                        } catch (Exception e) {

                            Toast.makeText(
                                    lost_item_description.this,
                                    "Unable to load selected image.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                }
        );

        // LOAD PREVIOUSLY SAVED DRAFT
        loadDraft();

        // OPEN GALLERY
        btnUploadImage.setOnClickListener(v -> openGallery());

        // CANCEL BUTTON
        btnCancel.setOnClickListener(v -> finish());

        // SAVE DRAFT BUTTON
        btnSaveDraft.setOnClickListener(v -> saveDraft());

        // PUBLISH BUTTON
        btnPublish.setOnClickListener(v -> publishItem());
    }

    // =====================================
    // OPEN PHONE GALLERY
    // =====================================

    private void openGallery() {

        imagePickerLauncher.launch(
                new String[]{"image/*"}
        );
    }

    // =====================================
    // SAVE DRAFT
    // =====================================

    private void saveDraft() {

        String productName =
                etProductName.getText().toString().trim();

        String productDescription =
                etProductDescription.getText().toString().trim();

        SharedPreferences.Editor editor =
                draftPreferences.edit();

        editor.putString(
                KEY_PRODUCT_NAME,
                productName
        );

        editor.putString(
                KEY_PRODUCT_DESCRIPTION,
                productDescription
        );

        // SAVE IMAGE URI
        if (selectedImageUri != null) {

            editor.putString(
                    KEY_IMAGE_URI,
                    selectedImageUri.toString()
            );
        }

        // MARK THAT A DRAFT EXISTS
        editor.putBoolean(
                KEY_DRAFT_EXISTS,
                true
        );

        editor.apply();

        Toast.makeText(
                this,
                "Your draft has been saved!",
                Toast.LENGTH_LONG
        ).show();

        // RETURN TO DASHBOARD
        finish();
    }

    // =====================================
    // LOAD SAVED DRAFT
    // =====================================

    private void loadDraft() {

        boolean draftExists = draftPreferences.getBoolean(
                KEY_DRAFT_EXISTS,
                false
        );

        if (!draftExists) {
            return;
        }

        // RESTORE PRODUCT NAME
        String savedName = draftPreferences.getString(
                KEY_PRODUCT_NAME,
                ""
        );

        etProductName.setText(savedName);

        // RESTORE PRODUCT DESCRIPTION
        String savedDescription = draftPreferences.getString(
                KEY_PRODUCT_DESCRIPTION,
                ""
        );

        etProductDescription.setText(savedDescription);

        // RESTORE IMAGE
        String savedImage = draftPreferences.getString(
                KEY_IMAGE_URI,
                null
        );

        if (savedImage != null) {

            try {

                selectedImageUri = Uri.parse(savedImage);

                imgLostItem.setImageURI(selectedImageUri);

                imgLostItem.setScaleType(
                        ImageView.ScaleType.CENTER_CROP
                );

                if (tvUploadImage != null) {
                    tvUploadImage.setVisibility(View.GONE);
                }

            } catch (Exception e) {

                selectedImageUri = null;

                Toast.makeText(
                        this,
                        "Unable to restore image. Please select another image.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }

        Toast.makeText(
                this,
                "Your saved draft has been restored!",
                Toast.LENGTH_SHORT
        ).show();
    }

    // =====================================
    // PUBLISH ITEM
    // =====================================

    private void publishItem() {

        String productName =
                etProductName.getText().toString().trim();

        String productDescription =
                etProductDescription.getText().toString().trim();

        // CHECK IMAGE
        if (selectedImageUri == null) {

            Toast.makeText(
                    this,
                    "Please upload an item image.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // CHECK PRODUCT NAME
        if (productName.isEmpty()) {

            etProductName.setError(
                    "Please enter product name"
            );

            etProductName.requestFocus();

            return;
        }

        // CHECK DESCRIPTION
        if (productDescription.isEmpty()) {

            etProductDescription.setError(
                    "Please enter product description"
            );

            etProductDescription.requestFocus();

            return;
        }

        // Disable publish button to prevent double submission
        btnPublish.setEnabled(false);

        // Prepare data for Firestore
        Map<String, Object> itemMap = new HashMap<>();
        itemMap.put("productName", productName);
        itemMap.put("productDescription", productDescription);
        itemMap.put("imageUri", selectedImageUri.toString());
        itemMap.put("timestamp", FieldValue.serverTimestamp());
        itemMap.put("userId", mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : "anonymous");

        db.collection("lost_items")
                .add(itemMap)
                .addOnSuccessListener(documentReference -> {
                    // CLEAR DRAFT AFTER SUCCESSFUL SUBMISSION
                    draftPreferences.edit()
                            .clear()
                            .apply();

                    Toast.makeText(
                            this,
                            "Item published successfully!",
                            Toast.LENGTH_LONG
                    ).show();

                    // Navigate to Submitted activity
                    Intent intent = new Intent(lost_item_description.this, submitted.class);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnPublish.setEnabled(true);
                    Toast.makeText(
                            this,
                            "Failed to publish item: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
