package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class TaskDetailsActivity extends AppCompatActivity {

    private EditText editTextTaskName, editTextDescription;
    private Button buttonMarkAsComplete;
    private ImageView backButton;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String taskId = null; // To store the ID if we are editing

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        editTextTaskName = findViewById(R.id.editTextTaskName);
        editTextDescription = findViewById(R.id.editTextDescription);
        buttonMarkAsComplete = findViewById(R.id.buttonMarkAsComplete);
        backButton = findViewById(R.id.imageViewBack);

        // Check if we are editing an existing task
        if (getIntent().hasExtra("taskId")) {
            taskId = getIntent().getStringExtra("taskId");
            String title = getIntent().getStringExtra("title");
            String description = getIntent().getStringExtra("description");

            editTextTaskName.setText(title);
            editTextDescription.setText(description);
            buttonMarkAsComplete.setText("Update Task");
        } else {
            buttonMarkAsComplete.setText("Save Task");
        }

        backButton.setOnClickListener(v -> finish());

        buttonMarkAsComplete.setOnClickListener(v -> {
            String title = editTextTaskName.getText().toString().trim();
            String description = editTextDescription.getText().toString().trim();

            if (title.isEmpty()) {
                editTextTaskName.setError("Title required");
                return;
            }

            if (taskId != null) {
                updateTaskInFirebase(taskId, title, description);
            } else {
                saveTaskToFirebase(title, description);
            }
        });
    }

    private void saveTaskToFirebase(String title, String description) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getUid();

        Map<String, Object> task = new HashMap<>();
        task.put("title", title);
        task.put("description", description);
        task.put("userId", userId);
        task.put("completed", false);
        task.put("timestamp", com.google.firebase.Timestamp.now());

        db.collection("tasks")
                .add(task)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(TaskDetailsActivity.this, "Task Saved!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(TaskDetailsActivity.this, "Error saving task: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateTaskInFirebase(String taskId, String title, String description) {
        Map<String, Object> taskUpdates = new HashMap<>();
        taskUpdates.put("title", title);
        taskUpdates.put("description", description);

        db.collection("tasks").document(taskId)
                .update(taskUpdates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(TaskDetailsActivity.this, "Task Updated!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(TaskDetailsActivity.this, "Error updating task: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
