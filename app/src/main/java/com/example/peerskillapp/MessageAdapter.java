package com.example.peerskillapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.core.content.ContextCompat; // Import for ContextCompat
import android.widget.LinearLayout; // ADDED: Import for LinearLayout.LayoutParams

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth; // To check current user for message alignment
import com.example.peerskillapp.models.ChatMessage; // Import your ChatMessage data model

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private List<ChatMessage> messageList;
    private String currentUserId; // To differentiate between sent and received messages

    public MessageAdapter(List<ChatMessage> messageList) {
        this.messageList = messageList;
        // Get current user ID to align messages
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            this.currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        } else {
            this.currentUserId = ""; // No user logged in, handle accordingly
        }
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        ChatMessage message = messageList.get(position);

        holder.senderNameTextView.setText(message.getSenderName());
        holder.messageTextTextView.setText(message.getMessageText());

        // Format timestamp
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        holder.timestampTextView.setText(sdf.format(new Date(message.getTimestamp())));

        // Align messages: sent messages to the right, received to the left
        if (message.getSenderId() != null && message.getSenderId().equals(currentUserId)) {
            // Message sent by current user
            holder.messageCard.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.slate_blue)); // Use slate_blue for sent
            holder.messageTextTextView.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.white));
            holder.senderNameTextView.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.white));
            holder.timestampTextView.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.white));

            // Set gravity for the message content within the CardView
            ((LinearLayout.LayoutParams) holder.messageCard.getLayoutParams()).gravity = android.view.Gravity.END;

            // Adjust margins to push to the right (optional, can use gravity instead)
            // ((ViewGroup.MarginLayoutParams) holder.messageCard.getLayoutParams()).leftMargin = 100;
            // ((ViewGroup.MarginLayoutParams) holder.messageCard.getLayoutParams()).rightMargin = 0;
        } else {
            // Message received from another user
            holder.messageCard.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.white)); // White for received
            holder.messageTextTextView.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.black));
            holder.senderNameTextView.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.slate_blue)); // Slate blue for sender name
            holder.timestampTextView.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.darker_gray));

            // Set gravity for the message content within the CardView
            ((LinearLayout.LayoutParams) holder.messageCard.getLayoutParams()).gravity = android.view.Gravity.START;

            // ((ViewGroup.MarginLayoutParams) holder.messageCard.getLayoutParams()).leftMargin = 0;
            // ((ViewGroup.MarginLayoutParams) holder.messageCard.getLayoutParams()).rightMargin = 100;
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    /**
     * Updates the adapter's data set and notifies the RecyclerView to refresh.
     * @param newMessageList The new list of messages to display.
     */
    public void setMessages(List<ChatMessage> newMessageList) {
        this.messageList = newMessageList;
        notifyDataSetChanged();
    }

    public static class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView senderNameTextView;
        TextView messageTextTextView;
        TextView timestampTextView;
        CardView messageCard;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            senderNameTextView = itemView.findViewById(R.id.senderNameTextView);
            messageTextTextView = itemView.findViewById(R.id.messageTextTextView);
            timestampTextView = itemView.findViewById(R.id.timestampTextView);
            messageCard = itemView.findViewById(R.id.messageCard);
        }
    }
}
