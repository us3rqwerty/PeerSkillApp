package com.example.peerskillapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView; // Import ImageView
import android.widget.TextView;
import android.widget.Toast; // Import Toast
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.peerskillapp.models.Skill;
import com.google.firebase.auth.FirebaseAuth; // Import FirebaseAuth
import com.google.firebase.auth.FirebaseUser; // Import FirebaseUser
import com.google.firebase.database.DatabaseReference; // Import DatabaseReference
import com.google.firebase.database.FirebaseDatabase; // Import FirebaseDatabase

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SkillAdapter extends RecyclerView.Adapter<SkillAdapter.SkillViewHolder> {

    private List<Skill> skills;
    private Context context;
    // Add a reference to the Firebase user
    private FirebaseUser currentUser;

    public SkillAdapter(List<Skill> skills, Context context) {
        this.skills = skills;
        this.context = context;
        // Get the currently logged-in user
        this.currentUser = FirebaseAuth.getInstance().getCurrentUser();
    }

    @NonNull
    @Override
    public SkillViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_skill, parent, false);
        return new SkillViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SkillViewHolder holder, int position) {
        Skill skill = skills.get(position);

        if (skill != null) {
            holder.titleTextView.setText(skill.getTitle());
            holder.descriptionTextView.setText(skill.getDescription());
            holder.categoryTextView.setText(skill.getCategory());
            holder.userNameTextView.setText("Posted by: " + skill.getUserName());

            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            String formattedDate = sdf.format(new Date(skill.getTimestamp()));
            holder.timestampTextView.setText("Posted on " + formattedDate);

            // Check if the skill belongs to the current user 12/7
            if (currentUser != null && currentUser.getUid().equals(skill.getUserId())) {
                // If it's the current user's post, show the delete icon
                holder.deleteIcon.setVisibility(View.VISIBLE);
                holder.deleteIcon.setOnClickListener(v -> {
                    // Call the method to delete the skill
                    deleteSkill(skill.getSkillId());
                });
            } else {
                // If not, hide the delete icon
                holder.deleteIcon.setVisibility(View.GONE);
            }

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, MatchingActivity.class);
                intent.putExtra("POSTER_USER_ID", skill.getUserId());
                intent.putExtra("POSTER_USER_NAME", skill.getUserName());
                context.startActivity(intent);
            });
        }
    }

    @Override
    public int getItemCount() {
        return skills.size();
    }

    public void setSkills(List<Skill> newSkills) {
        this.skills = newSkills;
        notifyDataSetChanged();
    }

    // Method to delete a skill from Firebase
    private void deleteSkill(String skillId) {
        DatabaseReference skillRef = FirebaseDatabase.getInstance().getReference("skills").child(skillId);
        skillRef.removeValue().addOnSuccessListener(aVoid -> {
            Toast.makeText(context, "Skill deleted successfully!", Toast.LENGTH_SHORT).show();
        }).addOnFailureListener(e -> {
            Toast.makeText(context, "Failed to delete skill: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    static class SkillViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView;
        TextView descriptionTextView;
        TextView categoryTextView;
        TextView userNameTextView;
        TextView timestampTextView;
        ImageView deleteIcon; // Reference for the delete icon 20/7

        SkillViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.skillTitle);
            descriptionTextView = itemView.findViewById(R.id.skillDescription);
            categoryTextView = itemView.findViewById(R.id.skillCategory);
            userNameTextView = itemView.findViewById(R.id.skillUserName);
            timestampTextView = itemView.findViewById(R.id.skillTimestamp);
            deleteIcon = itemView.findViewById(R.id.deleteIcon);
        }
    }
}