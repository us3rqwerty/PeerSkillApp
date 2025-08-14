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



        saveButton.setOnClickListener(v -> {
            finish();
        });
    }
}