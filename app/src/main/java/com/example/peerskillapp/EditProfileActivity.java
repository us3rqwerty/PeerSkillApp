package com.example.peerskillapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

public class EditProfileActivity extends AppCompatActivity {

    private EditText nameEditText;
    private Button saveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Initialize UI elements
        nameEditText = findViewById(R.id.nameEditText);
        saveButton = findViewById(R.id.saveButton);

        // TODO: Load the current user's data into the EditText fields
        // For example: nameEditText.setText(currentUser.getName());

        saveButton.setOnClickListener(v -> {
            // TODO: Implement logic to save the new profile data to Firebase
            finish();
        });
    }
}