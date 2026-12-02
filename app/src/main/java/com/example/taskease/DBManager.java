package com.example.taskease;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DBManager {

    // this is for the link to our Firebase Realtime Database
    private static final String DB_URL =
            "https://taskease-d8588-default-rtdb.asia-southeast1.firebasedatabase.app/";

    // this is for keeping only one DBManager for the whole app
    private static DBManager instance;

    // this is for remembering which place we are listening to, so we can stop later
    private DatabaseReference listenedRef;

    // this is for sending back results to the screens that call DBManager
    public interface Callback { void onResult(boolean success, String message); }
    public interface TasksListener { void onTasks(List<TaskItem> tasks); }
    public interface BioListener { void onBio(String bio); }

    // this is for getting the one shared DBManager
    public static DBManager getInstance() {
        if (instance == null) instance = new DBManager();
        return instance;
    }

    // this is for getting the folder of the logged-in user (holds their tasks and bio)
    private DatabaseReference userRef() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String uid = (user == null) ? "guest" : user.getUid();
        return FirebaseDatabase.getInstance(DB_URL).getReference("users").child(uid);
    }

    // this is for getting the task folder of the logged-in user
    private DatabaseReference tasksRef() {
        return userRef().child("tasks");
    }

    // this is for saving a new task
    public void addTask(TaskItem task, Callback cb) {
        DatabaseReference ref = tasksRef();
        String id = ref.push().getKey();
        task.id = id;
        ref.child(id).setValue(task)
                .addOnSuccessListener(v -> cb.onResult(true, "Task saved"))
                .addOnFailureListener(e -> cb.onResult(false, e.getMessage()));
    }

    // this is for giving a brand new account 3 starter tasks (only called at sign up)
    public void seedStarterTasks() {
        Callback ignore = (ok, msg) -> { };
        addTask(new TaskItem("Review class notes", 25, "High", "Moderate", "Academic"), ignore);
        addTask(new TaskItem("Reply to org messages", 15, "Medium", "Light", "Org"), ignore);
        addTask(new TaskItem("Tidy up your desk", 10, "Low", "Light", "Personal"), ignore);
    }

    // this is for marking a task as completed and saving how long it really took
    public void completeTask(String id, int actualMinutes, Callback cb) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "completed");
        updates.put("actualMinutes", actualMinutes);
        updates.put("completedAt", System.currentTimeMillis());
        tasksRef().child(id).updateChildren(updates)
                .addOnSuccessListener(v -> cb.onResult(true, "Task completed"))
                .addOnFailureListener(e -> cb.onResult(false, e.getMessage()));
    }

    // this is for loading the logged-in user's tasks, and reloading whenever they change
    public ValueEventListener listenTasks(TasksListener listener) {
        listenedRef = tasksRef();
        return listenedRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<TaskItem> list = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    TaskItem t = child.getValue(TaskItem.class);
                    if (t != null) {
                        t.id = child.getKey();
                        list.add(t);
                    }
                }
                listener.onTasks(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    // this is for stopping a listener when a screen closes
    public void stopListening(ValueEventListener l) {
        if (l != null && listenedRef != null) listenedRef.removeEventListener(l);
    }

    // this is for saving the user's name and email in the database (called at sign up)
    public void saveUserInfo(String name, String email) {
        userRef().child("name").setValue(name);
        userRef().child("email").setValue(email);
    }
    // this is for saving the bio from the Profile screen
    public void saveBio(String bio, Callback cb) {
        userRef().child("bio").setValue(bio)
                .addOnSuccessListener(v -> cb.onResult(true, "Saved"))
                .addOnFailureListener(e -> cb.onResult(false, e.getMessage()));
    }

    // this is for loading the bio once
    public void loadBio(BioListener l) {
        userRef().child("bio").get().addOnSuccessListener(snap -> {
            String bio = snap.getValue(String.class);
            l.onBio(bio == null ? "" : bio);
        });
    }
}