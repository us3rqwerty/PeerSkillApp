package com.example.peerskillapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.example.peerskillapp.models.Skill;
import com.example.peerskillapp.models.User;

import java.util.UUID;

public class PostSkillActivity extends AppCompatActivity {

    private static final String TAG = "PostSkillActivity";

    private EditText skillNameEditText;
    private EditText skillDescriptionEditText;
    private Spinner categorySpinner;
    private RadioGroup typeRadioGroup;
    private Button postButton;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_skill);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Initialize UI elements using the correct IDs from your XML
        skillNameEditText = findViewById(R.id.skillNameEditText);
        skillDescriptionEditText = findViewById(R.id.skillDescriptionEditText);
        categorySpinner = findViewById(R.id.categorySpinner);
        typeRadioGroup = findViewById(R.id.typeRadioGroup);
        postButton = findViewById(R.id.postButton);

        // Populate the Spinner with categories from a string array
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.skill_categories, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);

        // Set up the post button click listener
        postButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                postSkill();
            }
        });
    }

    private void postSkill() {
        // Get data from the UI fields
        String title = skillNameEditText.getText().toString().trim();
        String description = skillDescriptionEditText.getText().toString().trim();
        String category = categorySpinner.getSelectedItem().toString();

        // Basic input validation
        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(description) || TextUtils.isEmpty(category)) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get current user and a unique ID
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in. Please log in to post a skill.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        String userId = currentUser.getUid();
        String skillId = mDatabase.child("skills").push().getKey();
        long timestamp = System.currentTimeMillis();

        // Fetch the current user's name from the "users" node in the database
        mDatabase.child("users").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                User user = dataSnapshot.getValue(User.class);
                if (user != null && user.getName() != null) {
                    String userName = user.getName();
                    Log.d(TAG, "User name fetched: " + userName);

                    Skill skill = new Skill(skillId, title, description, category, userId, userName, timestamp);

                    // Save the skill to the Firebase Realtime Database
                    mDatabase.child("skills").child(skillId).setValue(skill)
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    Toast.makeText(PostSkillActivity.this, "Skill posted successfully!", Toast.LENGTH_SHORT).show();
                                    finish(); // Close the activity and return to the previous one
                                } else {
                                    Toast.makeText(PostSkillActivity.this, "Failed to post skill: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                                }
                            });
                } else {
                    Log.e(TAG, "User data not found or name is null.");
                    Toast.makeText(PostSkillActivity.this, "Could not retrieve user name. Post failed.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "Database error while fetching user name: " + databaseError.getMessage());
                Toast.makeText(PostSkillActivity.this, "Failed to retrieve user name: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}