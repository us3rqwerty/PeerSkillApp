package com.example.peerskillapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.peerskillapp.SkillAdapter;
import com.example.peerskillapp.models.Skill;
import com.example.peerskillapp.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class UserProfileActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private FirebaseUser currentUser;

    private TextView nameTextView;
    private Button editProfileButton;
    private RecyclerView skillsRecyclerView;
    private SkillAdapter skillAdapter;
    private List<Skill> skillList;
    private String profileUserId; // Variable to store the ID of the user whose profile we are viewing

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);

        // Initialize Firebase Auth and Database
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Initialize UI elements
        nameTextView = findViewById(R.id.nameTextView);
        editProfileButton = findViewById(R.id.editProfileButton);
        skillsRecyclerView = findViewById(R.id.skillsRecyclerView);

        // Setup RecyclerView
        skillsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        skillList = new ArrayList<>();
        // The SkillAdapter requires the context to start a new activity
        skillAdapter = new SkillAdapter(skillList, this);
        skillsRecyclerView.setAdapter(skillAdapter);

        if (currentUser == null) {
            // No user is logged in, redirect to login screen
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Get the userId from the Intent, or use the current user's ID if it's not provided
        Intent intent = getIntent();
        profileUserId = intent.getStringExtra("USER_ID");
        if (profileUserId == null || profileUserId.isEmpty()) {
            profileUserId = currentUser.getUid();
        }

        // Only show the Edit Profile button if the user is viewing their own profile
        if (!profileUserId.equals(currentUser.getUid())) {
            editProfileButton.setVisibility(View.GONE);
        }

        loadUserProfile(profileUserId);

        // Set up the edit profile button click listener
        editProfileButton.setOnClickListener(v -> {
            Intent editIntent = new Intent(UserProfileActivity.this, EditProfileActivity.class);
            startActivity(editIntent);
        });
    }

    /**
     * Loads the user's profile data from Firebase Realtime Database.
     * @param userId The UID of the user whose profile to load.
     */
    private void loadUserProfile(String userId) {
        mDatabase.child("users").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                User user = dataSnapshot.getValue(User.class);
                if (user != null) {
                    nameTextView.setText(user.getName());
                } else {
                    Toast.makeText(UserProfileActivity.this, "User data not found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(UserProfileActivity.this, "Failed to load user profile: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Also load the skills posted by this user
        loadUserSkills(userId);
    }

    /**
     * Loads the skills posted by the current user from Firebase.
     * @param userId The UID of the user whose skills to load.
     */
    private void loadUserSkills(String userId) {
        mDatabase.child("skills").orderByChild("userId").equalTo(userId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                skillList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Skill skill = snapshot.getValue(Skill.class);
                    if (skill != null) {
                        skillList.add(skill);
                    }
                }
                skillAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(UserProfileActivity.this, "Failed to load skills: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}