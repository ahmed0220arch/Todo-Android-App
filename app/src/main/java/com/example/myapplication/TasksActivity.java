package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class TasksActivity extends AppCompatActivity {

    private ImageView addTaskButton;
    private LinearLayout tasksContainer;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        addTaskButton = findViewById(R.id.imageViewAddTask);
        tasksContainer = findViewById(R.id.tasksContainer);

        addTaskButton.setOnClickListener(v -> {
            startActivity(new Intent(TasksActivity.this, TaskDetailsActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        if (mAuth.getCurrentUser() == null) return;
        
        String userId = mAuth.getCurrentUser().getUid();
        tasksContainer.removeAllViews();

        db.collection("tasks")
                .whereEqualTo("userId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String taskId = document.getId();
                            String title = document.getString("title");
                            String description = document.getString("description");
                            addTaskView(taskId, title, description);
                        }
                    } else {
                        Toast.makeText(TasksActivity.this, "Error getting tasks", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void addTaskView(String taskId, String title, String description) {
        LinearLayout taskLayout = new LinearLayout(this);
        taskLayout.setOrientation(LinearLayout.HORIZONTAL);
        taskLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        taskLayout.setPadding(48, 0, 48, 48);

        // Checkbox deletes the task
        CheckBox checkBox = new CheckBox(this);
        checkBox.setOnClickListener(v -> deleteTask(taskId));
        taskLayout.addView(checkBox);

        // Text container handles the click to update
        LinearLayout textContainer = new LinearLayout(this);
        textContainer.setOrientation(LinearLayout.VERTICAL);
        textContainer.setPadding(48, 0, 0, 0);
        
        // Make the text area clickable to open details
        textContainer.setOnClickListener(v -> {
            Intent intent = new Intent(TasksActivity.this, TaskDetailsActivity.class);
            intent.putExtra("taskId", taskId);
            intent.putExtra("title", title);
            intent.putExtra("description", description);
            startActivity(intent);
        });

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(16);
        titleView.setTextColor(getResources().getColor(android.R.color.black));

        TextView descView = new TextView(this);
        descView.setText(description);
        descView.setTextSize(14);
        descView.setTextColor(getResources().getColor(android.R.color.darker_gray));

        textContainer.addView(titleView);
        textContainer.addView(descView);

        taskLayout.addView(textContainer);
        tasksContainer.addView(taskLayout);
    }

    private void deleteTask(String taskId) {
        db.collection("tasks").document(taskId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(TasksActivity.this, "Task Deleted", Toast.LENGTH_SHORT).show();
                    loadTasks(); // Refresh the list
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(TasksActivity.this, "Error deleting task", Toast.LENGTH_SHORT).show();
                });
    }
}
