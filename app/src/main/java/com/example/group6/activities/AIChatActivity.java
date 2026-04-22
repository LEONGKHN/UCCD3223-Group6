package com.example.group6.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group6.R;

import java.util.ArrayList;
import java.util.List;

public class AIChatActivity extends AppCompatActivity {

    private RecyclerView rvChat;
    private EditText etMessage;
    private ChatAdapter adapter;
    private List<ChatMessage> messages;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_chat);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarChat);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvChat = findViewById(R.id.rvChat);
        etMessage = findViewById(R.id.etMessage);
        findViewById(R.id.btnSend).setOnClickListener(v -> sendMessage());

        messages = new ArrayList<>();
        messages.add(new ChatMessage("Hello! I am your AI Health Assistant. How can I help you today?", false));
        
        adapter = new ChatAdapter(messages);
        rvChat.setLayoutManager(new LinearLayoutManager(this));
        rvChat.setAdapter(adapter);
    }

    private void sendMessage() {
        String query = etMessage.getText().toString().trim();
        if (query.isEmpty()) return;

        messages.add(new ChatMessage(query, true));
        etMessage.setText("");
        adapter.notifyItemInserted(messages.size() - 1);
        rvChat.scrollToPosition(messages.size() - 1);

        // AI Logic: Simple Rule-based response for Health Tracker
        String response = getAIResponse(query.toLowerCase());
        
        rvChat.postDelayed(() -> {
            messages.add(new ChatMessage(response, false));
            adapter.notifyItemInserted(messages.size() - 1);
            rvChat.scrollToPosition(messages.size() - 1);
        }, 1000);
    }

    private String getAIResponse(String query) {
        if (query.contains("water") || query.contains("drink")) {
            return "Drinking water is essential! You should aim for 8 glasses a day to keep your energy high.";
        } else if (query.contains("workout") || query.contains("exercise")) {
            return "Consistency is key! Try our 'Morning Stretch' routine to start your day right.";
        } else if (query.contains("streak")) {
            return "Streaks show your dedication! Every consecutive day you log a habit, your streak grows 🔥.";
        } else if (query.contains("mood") || query.contains("feeling")) {
            return "Tracking your mood helps identify energy patterns. Try to log your mood every afternoon!";
        } else if (query.contains("goal")) {
            return "You can customize your daily targets in the Settings page to fit your personal needs.";
        } else {
            return "That's a great question! As your Health Tracker AI, I recommend staying consistent with your daily protocols.";
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }

    // Chat Message Model
    private static class ChatMessage {
        String text;
        boolean isUser;
        ChatMessage(String text, boolean isUser) { this.text = text; this.isUser = isUser; }
    }

    // Chat Adapter
    private class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private List<ChatMessage> list;
        ChatAdapter(List<ChatMessage> list) { this.list = list; }

        @Override
        public int getItemViewType(int position) { return list.get(position).isUser ? 1 : 0; }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            int layout = (viewType == 1) ? android.R.layout.simple_list_item_1 : android.R.layout.simple_list_item_2;
            View v = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
            return new RecyclerView.ViewHolder(v) {};
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            TextView tv = holder.itemView.findViewById(android.R.id.text1);
            tv.setText(list.get(position).text);
            if (list.get(position).isUser) tv.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_END);
        }

        @Override
        public int getItemCount() { return list.size(); }
    }
}
