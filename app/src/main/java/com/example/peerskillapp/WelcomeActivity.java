package com.example.peerskillapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        Button joinNowButton = findViewById(R.id.joinNowButton);
        TextView loginLink = findViewById(R.id.loginLink);

        joinNowButton.setOnClickListener(v -> {
            // Navigate to the Signup page
            Intent intent = new Intent(WelcomeActivity.this, SignupActivity.class);
            startActivity(intent);
        });

        loginLink.setOnClickListener(v -> {
            // Navigate to the Login page
            Intent intent = new Intent(WelcomeActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }
}