package com.paingphyomyatdin.fitlife;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ExerciseActivity extends AppCompatActivity
        implements ExerciseAdapter.OnSelectionChangedListener {

    RecyclerView recyclerView;
    ExerciseAdapter adapter;
    List<Exercise> exerciseList;
    FirebaseFirestore db;
    String routineId, routineTitle;
    TextView routineTitleTxt;
    ImageView backBtn, addExerciseIcon;
    String userId;
    MaterialButton sendExerciseBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_exercise);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Reload exercises on activity launch after adding
        ActivityResultLauncher<Intent> addExerciseLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.StartActivityForResult(),
                        result -> {
                            if (result.getResultCode() == RESULT_OK) {
                                loadExercises();
                            }
                        }
                );

        // Reload exercises on activity launch after editing
        ActivityResultLauncher<Intent> editExerciseLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.StartActivityForResult(),
                        result -> {
                            if (result.getResultCode() == RESULT_OK) {
                                loadExercises();
                            }
                        }
                );

        // Initialize Firebase Auth
        FirebaseAuth mAuth = FirebaseAuth.getInstance();

        // Get current uid from Firebase Auth
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;
        userId = user.getUid();

        // Get clicked routine's id and title
        routineId = getIntent().getStringExtra("ROUTINE_ID");
        routineTitle = getIntent().getStringExtra("ROUTINE_TITLE");

        // Set routine title to clicked title
        routineTitleTxt = findViewById(R.id.routineExerciseTitle);
        routineTitleTxt.setText(routineTitle);

        // Go back to Dashboard when back btn is clicked
        backBtn = findViewById(R.id.backBtnFromExercises);
        backBtn.setOnClickListener(v -> finish());

        // Switch to AddExerciseActivity when add exercise icon is clicked
        addExerciseIcon = findViewById(R.id.addExerciseIcon);
        addExerciseIcon.setOnClickListener(view -> {
            Intent intent = new Intent(this, AddExerciseActivity.class);
            intent.putExtra("ROUTINE_ID", routineId);
            addExerciseLauncher.launch(intent);
        });

        // Exercise recycler view setup
        recyclerView = findViewById(R.id.exercisesRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        exerciseList = new ArrayList<>();

        // Toggle isCompleted based on isChecked
        adapter = new ExerciseAdapter(exerciseList, (exercise, isChecked) -> {
            db.collection("users")
                    .document(userId)
                    .collection("workout_routines")
                    .document(routineId)
                    .collection("exercises")
                    .document(exercise.getId())
                    .update("isCompleted", isChecked);
        }, this, routineId, editExerciseLauncher);

        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        // Implement swipe gestures
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0,
                        ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

                    // no drag and drop
                    @Override
                    public boolean onMove(
                            RecyclerView recyclerView,
                            RecyclerView.ViewHolder viewHolder,
                            RecyclerView.ViewHolder target) {
                        return false;
                    }

                    // Actions based on left and right swipes
                    @Override
                    public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {

                        // Disable swipe while exercise selection
                        if (!adapter.getSelectedExercises().isEmpty()) {
                            adapter.notifyItemChanged(viewHolder.getAdapterPosition());
                            return;
                        }

                        int position = viewHolder.getAdapterPosition();
                        Exercise exercise = exerciseList.get(position);

                        if (direction == ItemTouchHelper.RIGHT) {
                            exercise.setIsCompleted(true);
                            markExerciseCompleted(exercise);
                            adapter.notifyItemChanged(position);

                        } else if (direction == ItemTouchHelper.LEFT) {
                            deleteExercise(exercise, position);
                        }
                    }
                };

        // Attach ItemTouchHelper to recycler view
        new ItemTouchHelper(callback).attachToRecyclerView(recyclerView);

        // Load exercises
        loadExercises();

        // Clear selection on back btn pressed
        getOnBackPressedDispatcher().addCallback(this,
                new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {

                if (adapter != null && !adapter.getSelectedExercises().isEmpty()) {
                    adapter.clearSelection();
                } else {
                    // Allow normal back navigation
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        sendExerciseBtn = findViewById(R.id.sendExerciseFab);

        // Send message via SMS on click
        sendExerciseBtn.setOnClickListener(view -> {
            List<Exercise> selectedExercises = adapter.getSelectedExercises();

            if (selectedExercises.isEmpty()) return;

            String message = buildExerciseMessage(selectedExercises);

            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(android.net.Uri.parse("smsto:"));
            intent.putExtra("sms_body", message);

            startActivity(intent);
            adapter.clearSelection();
        });
    }

    // Method to load exercises from Firestore
    private void loadExercises() {
        db.collection("users")
                .document(userId)
                .collection("workout_routines")
                .document(routineId)
                .collection("exercises")
                .get()
                .addOnSuccessListener(query -> {
                    exerciseList.clear();
                    for (DocumentSnapshot doc : query) {
                        Exercise e = doc.toObject(Exercise.class);
                        if (e != null) {
                            e.setId(doc.getId());
                            exerciseList.add(e);
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    // Method to mark exercise as completed
    private void markExerciseCompleted(Exercise exercise) {
        db.collection("users")
                .document(userId)
                .collection("workout_routines")
                .document(routineId)
                .collection("exercises")
                .document(exercise.getId())
                .update("isCompleted", exercise.getIsCompleted());
    }

    // Method to delete exercise
    private void deleteExercise(Exercise exercise, int position) {
        db.collection("users")
                .document(userId)
                .collection("workout_routines")
                .document(routineId)
                .collection("exercises")
                .document(exercise.getId())
                .delete()
                .addOnSuccessListener(v -> {
                    exerciseList.remove(position);
                    adapter.notifyItemRemoved(position);
                });
    }

    // On exercise selection changed
    @Override
    public void onSelectionChanged(int selectedCount, boolean selectionMode) {

        // Show selected count
        if (selectionMode) {
            routineTitleTxt.setText(selectedCount + " selected");
            sendExerciseBtn.setVisibility(View.VISIBLE);
        } else {
            routineTitleTxt.setText(routineTitle);
            sendExerciseBtn.setVisibility(View.GONE);
        }
    }

    // Method to prepare message for SMS
    private String buildExerciseMessage(List<Exercise> selectedExercises) {

        StringBuilder message = new StringBuilder();
        message.append("Workout equipment list:\n\n");

        for (Exercise e : selectedExercises) {
            message.append("• ")
                    .append(e.getName())
                    .append(" – ")
                    .append(e.getEquipment())
                    .append("\n");
        }

        return message.toString();
    }
}