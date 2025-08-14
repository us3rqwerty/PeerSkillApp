package com.example.peerskillapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.peerskillapp.models.Conversation;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ConversationAdapter extends RecyclerView.Adapter<ConversationAdapter.ConversationViewHolder> {

    private List<Conversation> conversationList;
    private Context context;

    public ConversationAdapter(List<Conversation> conversationList, Context context) {
        this.conversationList = conversationList;
        this.context = context;
    }

    @NonNull
    @Override
    public ConversationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_conversation, parent, false);
        return new ConversationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ConversationViewHolder holder, int position) {
        Conversation conversation = conversationList.get(position);

        holder.participantNameTextView.setText("Chat with: " + conversation.getOtherParticipantName());
        holder.lastMessageTextView.setText("Last message: " + conversation.getLastMessageText());

        // Format timestamp
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault());
        holder.lastMessageTimeTextView.setText(sdf.format(new Date(conversation.getLastMessageTimestamp())));

        // Set OnClickListener for the entire conversation item
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Launch MatchingActivity when a conversation is clicked
                Intent intent = new Intent(context, MatchingActivity.class);
                intent.putExtra("POSTER_USER_ID", conversation.getOtherParticipantId());
                intent.putExtra("POSTER_USER_NAME", conversation.getOtherParticipantName());
                context.startActivity(intent);

                Toast.makeText(context, "Opening chat with " + conversation.getOtherParticipantName(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return conversationList.size();
    }


    public void setConversations(List<Conversation> newConversationList) {
        this.conversationList = newConversationList;
        notifyDataSetChanged();
    }

    public static class ConversationViewHolder extends RecyclerView.ViewHolder {
        TextView participantNameTextView;
        TextView lastMessageTextView;
        TextView lastMessageTimeTextView;
        CardView conversationCard;

        public ConversationViewHolder(@NonNull View itemView) {
            super(itemView);
            participantNameTextView = itemView.findViewById(R.id.participantNameTextView);
            lastMessageTextView = itemView.findViewById(R.id.lastMessageTextView);
            lastMessageTimeTextView = itemView.findViewById(R.id.lastMessageTimeTextView);
            // conversationCard = itemView.findViewById(R.id.conversationCard);
        }
    }
}
