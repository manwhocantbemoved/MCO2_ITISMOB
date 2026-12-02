package com.example.taskease;

public class TaskItem {

    // this is for the details of one task (these names match the fields saved in Firebase)
    public String id;
    public String name;
    public int duration;
    public String priority;
    public String energy;
    public String category;
    public String status = "pending";
    public int actualMinutes = 0;
    public long completedAt = 0;

    // this is for Firebase, which needs an empty constructor to load a task
    public TaskItem() {}

    // this is for making a new task from the Create Task form
    public TaskItem(String name, int duration, String priority, String energy, String category) {
        this.name = name;
        this.duration = duration;
        this.priority = priority;
        this.energy = energy;
        this.category = category;
    }
}