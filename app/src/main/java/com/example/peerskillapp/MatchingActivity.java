package com.example.peerskillapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log; // Import for Logcat debugging
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import com.example.peerskillapp.models.ChatMessage;
import com.example.peerskillapp.models.User;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MatchingActivity extends AppCompatActivity {

    private static final String TAG = "MatchingActivity";

    private TextView matchingWithTextView;
    private RecyclerView chatRecyclerView;
    private EditText messageEditText;
    private Button sendMessageButton;

    private MessageAdapter messageAdapter;
    private List<ChatMessage> messageList;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private DatabaseReference chatMessagesRef;
    private DatabaseReference usersRef;

    private String currentUserId;
    private String currentUserDisplayName;
    private String posterUserId;
    private String posterUserName;
    private String chatId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_matching);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();
        usersRef = mDatabase.child("users");

        // Get current user details
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to chat.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        currentUserId = currentUser.getUid();
        Log.d(TAG, "Current User ID: " + currentUserId); // Log current user ID

        // Initialize UI elements
        matchingWithTextView = findViewById(R.id.matchingWithTextView);
        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        messageEditText = findViewById(R.id.messageEditText);
        sendMessageButton = findViewById(R.id.sendMessageButton);

        // Setup RecyclerView
        messageList = new ArrayList<>();
        messageAdapter = new MessageAdapter(messageList);
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRecyclerView.setAdapter(messageAdapter);

        // Get data passed from SkillAdapter (the user who posted the skill)
        if (getIntent().hasExtra("POSTER_USER_ID")) {
            posterUserId = getIntent().getStringExtra("POSTER_USER_ID");
            posterUserName = getIntent().getStringExtra("POSTER_USER_NAME");
            Log.d(TAG, "Poster User ID: " + posterUserId); // Log poster user ID

            if (posterUserName != null && !posterUserName.isEmpty()) {
                matchingWithTextView.setText("Connecting with: " + posterUserName);
            } else {
                matchingWithTextView.setText("Connecting with User ID: " + posterUserId);
                Toast.makeText(this, "User name not available. Displaying ID.", Toast.LENGTH_SHORT).show();
            }

            // Generate a unique chat ID for this conversation
            chatId = generateChatId(currentUserId, posterUserId);
            Log.d(TAG, "Generated Chat ID: " + chatId); // Log the generated chat ID

            chatMessagesRef = mDatabase.child("chats").child(chatId).child("messages");

            // Load existing messages and listen for new ones
            loadMessages();
            // Fetch current user's name for sending messages
            fetchCurrentUserName();

        } else {
            Toast.makeText(this, "No user to match with provided.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set OnClickListener for the Send Message Button
        sendMessageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendMessage();
            }
        });
    }

    /**
     * Generates a unique chat ID for a conversation between two users.
     * Ensures the ID is consistent regardless of the order of user IDs.
     */
    private String generateChatId(String user1Id, String user2Id) {
        if (user1Id.compareTo(user2Id) < 0) {
            return user1Id + "_" + user2Id;
        } else {
            return user2Id + "_" + user1Id;
        }
    }

    /**
     * Fetches the current user's display name from Firebase to use when sending messages.
     */
    private void fetchCurrentUserName() {
        usersRef.child(currentUserId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                User user = dataSnapshot.getValue(User.class);
                if (user != null && user.getName() != null) {
                    currentUserDisplayName = user.getName();
                    Log.d(TAG, "Current User Display Name: " + currentUserDisplayName);
                } else {
                    currentUserDisplayName = "You";
                    Log.d(TAG, "Current User Display Name: " + currentUserDisplayName + " (fallback)");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                currentUserDisplayName = "You";
                Log.e(TAG, "Failed to fetch current user name: " + databaseError.getMessage());
                Toast.makeText(MatchingActivity.this, "Failed to fetch your name: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Sends a new chat message to Firebase Realtime Database.
     */
    private void sendMessage() {
        String messageText = messageEditText.getText().toString().trim();

        if (TextUtils.isEmpty(messageText)) {
            Toast.makeText(this, "Message cannot be empty.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUserDisplayName == null) {
            fetchCurrentUserName();
            Toast.makeText(this, "Please wait, fetching user data...", Toast.LENGTH_SHORT).show();
            return;
        }

        ChatMessage chatMessage = new ChatMessage(currentUserId, currentUserDisplayName, messageText, System.currentTimeMillis());

        chatMessagesRef.push().setValue(chatMessage)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        messageEditText.setText("");
                        // Scroll to the latest message after sending
                        chatRecyclerView.scrollToPosition(messageAdapter.getItemCount() - 1);
                        Log.d(TAG, "Message sent: " + messageText);
                    } else {
                        Log.e(TAG, "Failed to send message: " + task.getException().getMessage());
                        Toast.makeText(MatchingActivity.this, "Failed to send message: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    /**
     * Loads existing messages from Firebase and listens for new messages using ChildEventListener.
     * This listener is crucial for real-time updates.
     */
    private void loadMessages() {
        chatMessagesRef.orderByChild("timestamp").addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot dataSnapshot, String previousChildName) {
                ChatMessage message = dataSnapshot.getValue(ChatMessage.class);
                if (message != null) {
                    messageList.add(message);
                    // Sort messages by timestamp to ensure correct order
                    // This sort is important if messages arrive out of order, though orderByChild helps
                    Collections.sort(messageList, (m1, m2) -> Long.compare(m1.getTimestamp(), m2.getTimestamp()));
                    messageAdapter.setMessages(messageList); // Notify adapter
                    chatRecyclerView.scrollToPosition(messageAdapter.getItemCount() - 1); // Scroll to bottom
                    Log.d(TAG, "Message added: " + message.getMessageText());
                }
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot dataSnapshot, String previousChildName) {
                Log.d(TAG, "Message changed: " + dataSnapshot.getKey());
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {
                Log.d(TAG, "Message removed: " + dataSnapshot.getKey());
            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot dataSnapshot, String previousChildName) {
                Log.d(TAG, "Message moved: " + dataSnapshot.getKey());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "Failed to load messages: " + databaseError.getMessage());
                Toast.makeText(MatchingActivity.this, "Failed to load messages: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
