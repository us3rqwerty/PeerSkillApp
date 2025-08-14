package com.example.peerskillapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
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
import com.google.firebase.database.ChildEventListener; // Import for ChildEventListener

import com.example.peerskillapp.models.Conversation;
import com.example.peerskillapp.models.User;
import com.example.peerskillapp.models.ChatMessage; // Import ChatMessage for last message details
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator; // For sorting conversations
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MessagesActivity extends AppCompatActivity {

    private static final String TAG = "MessagesActivity";

    private RecyclerView conversationsRecyclerView;
    private TextView noConversationsTextView;
    private ConversationAdapter conversationAdapter;
    private List<Conversation> conversationList;
    private Map<String, Conversation> conversationsMap; // To easily update/remove conversations by chatId

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Get current user details
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Log.e(TAG, "onCreate: currentUser is NULL. Redirecting to LoginActivity.");
            Toast.makeText(this, "You must be logged in to view messages.", Toast.LENGTH_LONG).show();
            Intent loginIntent = new Intent(this, LoginActivity.class);
            startActivity(loginIntent);
            finish();
            return;
        }
        currentUserId = currentUser.getUid();
        Log.d(TAG, "onCreate: Current User ID: " + currentUserId);

        // Initialize UI elements
        conversationsRecyclerView = findViewById(R.id.conversationsRecyclerView);
        noConversationsTextView = findViewById(R.id.noConversationsTextView);

        // Setup RecyclerView
        conversationList = new ArrayList<>();
        conversationsMap = new HashMap<>(); // Initialize the map
        conversationAdapter = new ConversationAdapter(conversationList, this);
        conversationsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        conversationsRecyclerView.setAdapter(conversationAdapter);

        // Load conversations
        loadConversations();
    }

    /**
     * Loads all conversations for the current user from Firebase.
     * It listens to the 'chats' node to find conversations involving the current user.
     */
    private void loadConversations() {
        // Listen for all chats
        mDatabase.child("chats").addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot dataSnapshot, String previousChildName) {
                String chatId = dataSnapshot.getKey();
                // Check if the current user is part of this chat ID
                if (chatId != null && (chatId.contains(currentUserId + "_") || chatId.contains("_" + currentUserId))) {
                    // This chat involves the current user
                    String otherParticipantId = getOtherParticipantId(chatId, currentUserId);
                    if (otherParticipantId != null) {
                        fetchConversationDetails(chatId, otherParticipantId);
                    }
                }
                updateUI();
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot dataSnapshot, String previousChildName) {
                String chatId = dataSnapshot.getKey();
                if (chatId != null && (chatId.contains(currentUserId + "_") || chatId.contains("_" + currentUserId))) {
                    String otherParticipantId = getOtherParticipantId(chatId, currentUserId);
                    if (otherParticipantId != null) {
                        // Re-fetch details if chat content changes (e.g., new message)
                        fetchConversationDetails(chatId, otherParticipantId);
                    }
                }
                updateUI();
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {
                String chatId = dataSnapshot.getKey();
                if (chatId != null) {
                    conversationsMap.remove(chatId);
                    updateConversationListAndAdapter();
                }
                updateUI();
            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot dataSnapshot, String previousChildName) {

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "Failed to load chats: " + databaseError.getMessage());
                Toast.makeText(MessagesActivity.this, "Failed to load conversations: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
                updateUI();
            }
        });
    }

    /**
     * Extracts the ID of the other participant from a chat ID.
     */
    private String getOtherParticipantId(String chatId, String currentUserId) {
        String[] participants = chatId.split("_");
        if (participants.length == 2) {
            if (participants[0].equals(currentUserId)) {
                return participants[1];
            } else if (participants[1].equals(currentUserId)) {
                return participants[0];
            }
        }
        return null; // Should not happen if chatId is well-formed
    }

    /**
     * Fetches details (other participant's name, last message) for a specific conversation.
     */
    private void fetchConversationDetails(String chatId, String otherParticipantId) {
        // Fetch other participant's name
        mDatabase.child("users").child(otherParticipantId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot userSnapshot) {
                User otherUser = userSnapshot.getValue(User.class);
                String otherParticipantName = (otherUser != null && otherUser.getName() != null) ? otherUser.getName() : "Unknown User";

                // Fetch last message for this chat
                mDatabase.child("chats").child(chatId).child("messages").orderByKey().limitToLast(1)
                        .addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot messageSnapshot) {
                                String lastMessageText = "No messages yet.";
                                long lastMessageTimestamp = 0;

                                for (DataSnapshot msgSnap : messageSnapshot.getChildren()) {
                                    ChatMessage lastMessage = msgSnap.getValue(ChatMessage.class);
                                    if (lastMessage != null) {
                                        lastMessageText = lastMessage.getMessageText();
                                        lastMessageTimestamp = lastMessage.getTimestamp();
                                    }
                                }

                                // Create or update the Conversation object
                                Conversation conversation = new Conversation(
                                        chatId,
                                        otherParticipantId,
                                        otherParticipantName,
                                        lastMessageText,
                                        lastMessageTimestamp
                                );
                                conversationsMap.put(chatId, conversation);
                                updateConversationListAndAdapter();
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError databaseError) {
                                Log.e(TAG, "Failed to fetch last message for chat " + chatId + ": " + databaseError.getMessage());
                                // Even if message fails, still try to show the conversation
                                Conversation conversation = new Conversation(
                                        chatId,
                                        otherParticipantId,
                                        otherParticipantName,
                                        "Error loading message.",
                                        0
                                );
                                conversationsMap.put(chatId, conversation);
                                updateConversationListAndAdapter();
                            }
                        });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "Failed to fetch other participant name for chat " + chatId + ": " + databaseError.getMessage());
                // Even if user fails, still try to show the conversation
                Conversation conversation = new Conversation(
                        chatId,
                        otherParticipantId,
                        "Error User",
                        "Error loading conversation.",
                        0
                );
                conversationsMap.put(chatId, conversation);
                updateConversationListAndAdapter();
            }
        });
    }

    /**
     * Updates the conversationList from the map and notifies the adapter.
     * Also sorts the list by last message timestamp.
     */
    private void updateConversationListAndAdapter() {
        conversationList.clear();
        conversationList.addAll(conversationsMap.values());
        // Sort by last message timestamp, newest first
        Collections.sort(conversationList, (c1, c2) -> Long.compare(c2.getLastMessageTimestamp(), c1.getLastMessageTimestamp()));
        conversationAdapter.setConversations(conversationList);
        updateUI();
    }

    /**
     * Updates the visibility of the RecyclerView and the "No Conversations" TextView.
     */
    private void updateUI() {
        if (conversationList.isEmpty()) {
            noConversationsTextView.setVisibility(View.VISIBLE);
            conversationsRecyclerView.setVisibility(View.GONE);
        } else {
            noConversationsTextView.setVisibility(View.GONE);
            conversationsRecyclerView.setVisibility(View.VISIBLE);
        }
    }
}
