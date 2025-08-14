package com.example.peerskillapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import com.example.peerskillapp.models.Skill; // Import the Skill model
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private Button postSkillButton;
    private ImageView menuIcon;
    private TextView browseText;
    private ImageView bookmarkIcon;

    private RecyclerView skillsRecyclerView;
    private SkillAdapter skillAdapter;
    private List<Skill> allSkillList;
    private List<Skill> filteredSkillList;

    private Spinner categoryFilterSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase Auth and Database
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Initialize UI elements
        menuIcon = findViewById(R.id.menuIcon);
        browseText = findViewById(R.id.browseText);
        postSkillButton = findViewById(R.id.postSkillButton);
        bookmarkIcon = findViewById(R.id.bookmarkIcon);

        // Initialize RecyclerView
        skillsRecyclerView = findViewById(R.id.skillsRecyclerView);
        skillsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize skill lists
        allSkillList = new ArrayList<>();
        filteredSkillList = new ArrayList<>();
        skillAdapter = new SkillAdapter(filteredSkillList, this);
        skillsRecyclerView.setAdapter(skillAdapter);

        // Initialize and setup the Category Filter Spinner
        categoryFilterSpinner = findViewById(R.id.categoryFilterSpinner);
        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(this,
                R.array.skill_categories, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categoryFilterSpinner.setAdapter(categoryAdapter);

        // Set OnItemSelectedListener for the Spinner
        categoryFilterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCategory = parent.getItemAtPosition(position).toString();
                filterSkillsByCategory(selectedCategory);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                filterSkillsByCategory("All Categories");
            }
        });

        // Set OnClickListener for the Post Skill Button
        postSkillButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, PostSkillActivity.class);
                startActivity(intent);
            }
        });

        // Set OnClickListener for the menu icon to show the PopupMenu
        menuIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPopupMenu(v);
            }
        });

        // Set OnClickListener for the Bookmark Icon to navigate to MessagesActivity
        bookmarkIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MessagesActivity.class);
                startActivity(intent);
            }
        });

        // Load skills when the activity is created
        loadSkills();
    }

    /**
     * Fetches all skill data from Firebase Realtime Database and populates allSkillList.
     * After fetching, it triggers filtering based on the currently selected category.
     */
    private void loadSkills() {
        mDatabase.child("skills").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                allSkillList.clear();
                for (DataSnapshot postSnapshot : dataSnapshot.getChildren()) {
                    Skill skill = postSnapshot.getValue(Skill.class);
                    if (skill != null) {
                        allSkillList.add(skill);
                    }
                }
                String selectedCategory = categoryFilterSpinner.getSelectedItem().toString();
                filterSkillsByCategory(selectedCategory);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(MainActivity.this, "Failed to load skills: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Filters the allSkillList based on the selected category and updates the RecyclerView.
     * @param category The category to filter by. "All Categories" will show all skills.
     */
    private void filterSkillsByCategory(String category) {
        filteredSkillList.clear();

        if (category.equals("All Categories")) {
            filteredSkillList.addAll(allSkillList);
        } else {
            for (Skill skill : allSkillList) {
                if (skill.getCategory() != null && skill.getCategory().equals(category)) {
                    filteredSkillList.add(skill);
                }
            }
        }
        skillAdapter.setSkills(filteredSkillList);
    }

    /**
     * Displays a PopupMenu anchored to the given view.
     * @param view The view to anchor the popup menu to (e.g., the menu icon).
     */
    private void showPopupMenu(View view) {
        PopupMenu popup = new PopupMenu(MainActivity.this, view);
        popup.getMenuInflater().inflate(R.menu.main_menu, popup.getMenu());

        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.menu_my_profile) {
                    Intent intent = new Intent(MainActivity.this, UserProfileActivity.class);
                    startActivity(intent);
                    return true;
                } else if (id == R.id.menu_logout) {
                    mAuth.signOut();
                    Toast.makeText(MainActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MainActivity.this, WelcomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                    return true;
                }
                return false;
            }
        });
        popup.show();
    }
}