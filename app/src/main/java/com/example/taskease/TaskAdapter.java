package com.example.taskease;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.VH> {

    // this is for telling the Dashboard which task's Start button was tapped
    public interface OnStartClick { void onStart(TaskItem task); }

    // this is for the tasks shown in the list and the Start button listener
    private List<TaskItem> tasks = new ArrayList<>();
    private final OnStartClick listener;

    public TaskAdapter(OnStartClick listener) {
        this.listener = listener;
    }

    // this is for replacing the list with new tasks and refreshing the cards
    public void setTasks(List<TaskItem> newTasks) {
        tasks = newTasks;
        notifyDataSetChanged();
    }

    // this is for creating one task card from item_task.xml
    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new VH(v);
    }

    // this is for filling a card with the task's name, info, and Start button
    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        TaskItem t = tasks.get(position);
        holder.name.setText(t.name);
        holder.info.setText(t.priority + " priority - " + t.duration + " min");
        holder.start.setText("Start Focus Timer (" + t.duration + "m)");
        holder.start.setOnClickListener(v -> listener.onStart(t));
    }

    // this is for telling the list how many cards to show
    @Override
    public int getItemCount() {
        return tasks.size();
    }

    // this is for holding the views inside one task card
    static class VH extends RecyclerView.ViewHolder {
        TextView name, info;
        Button start;

        VH(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvItemName);
            info = itemView.findViewById(R.id.tvItemInfo);
            start = itemView.findViewById(R.id.btnItemFocus);
        }
    }
}