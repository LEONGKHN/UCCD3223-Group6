package com.example.group6.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.group6.R;
import com.example.group6.database.HabitLog;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private List<HabitLog> logs;

    public HistoryAdapter(List<HabitLog> logs) {
        this.logs = logs;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HabitLog log = logs.get(position);
        holder.tvType.setText(log.getActivityType());
        holder.tvDate.setText(log.getLogDate());
        holder.tvTime.setText(log.getLogTime());

        String emoji = "🏋️"; // Default to workout emoji for any workout routines
        switch (log.getActivityType()) {
            case "Water": emoji = "💧"; break;
            case "Break": emoji = "☕"; break;
            case "Stretch": emoji = "🧘"; break;
            case "Workout": emoji = "🏋️"; break;
        }
        holder.tvEmoji.setText(emoji);
    }

    @Override
    public int getItemCount() {
        return logs.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvDate, tvTime, tvEmoji;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvActivityEmoji);
            tvType = itemView.findViewById(R.id.tvActivityType);
            tvDate = itemView.findViewById(R.id.tvLogDate);
            tvTime = itemView.findViewById(R.id.tvLogTime);
        }
    }
}
