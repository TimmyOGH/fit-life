package com.paingphyomyatdin.fitlife;

import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    TextView displayName, workoutRoutineTitle, gestureHintTxt;
    ImageView menuIcon;
    LinearLayout menuLinearLayout;
    FloatingActionButton addWorkoutRoutineFab;
    private boolean isMenuOpen = false;
    RecyclerView recyclerView;
    WorkoutRoutineAdapter adapter;
    List<WorkoutRoutine> workoutRoutineList;
    FirebaseFirestore db;
    String userId;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private long lastShakeTime = 0;
    private static final float SHAKE_THRESHOLD = 8f;
    private static final int SHAKE_DELAY = 1000;
    MaterialButton logoutBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Register sensor
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        // Reload workout routines on activity launch
        ActivityResultLauncher<Intent> addRoutineLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.StartActivityForResult(),
                        result -> {
                            if (result.getResultCode() == RESULT_OK) {
                                loadWorkoutRoutines();
                            }
                        }
                );

        // Initialize FirebaseAuth
        FirebaseAuth mAuth = FirebaseAuth.getInstance();

        // Get and set current user's display name
        FirebaseUser user = mAuth.getCurrentUser();
        displayName = findViewById(R.id.displayNameDHB);

        if (user == null) return;
        userId = user.getUid();

        displayName.setText(user.getDisplayName());

        // Text views
        workoutRoutineTitle = findViewById(R.id.workoutRoutineTitle);
        gestureHintTxt = findViewById(R.id.gestureHintText);

        // Menu Linear Layout
        menuLinearLayout = findViewById(R.id.menuLinearLayout);

        // Toggle menu icon
        menuIcon = findViewById(R.id.menuIcon);
        menuIcon.setOnClickListener(view -> {

            if (isMenuOpen) {
                menuIcon.setImageResource(R.drawable.ic_menu);
                // Make menu content gone
                menuLinearLayout.setVisibility(View.GONE);

                // Make main dashboard content visible
                workoutRoutineTitle.setVisibility(View.VISIBLE);
                gestureHintTxt.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.VISIBLE);
            } else {
                menuIcon.setImageResource(R.drawable.ic_menu_close);
                // Make menu content visible
                menuLinearLayout.setVisibility(View.VISIBLE);

                // Make main dashboard content gone
                workoutRoutineTitle.setVisibility(View.GONE);
                gestureHintTxt.setVisibility(View.GONE);
                recyclerView.setVisibility(View.GONE);
            }

            // Flip state
            isMenuOpen = !isMenuOpen;
        });

        // Switch to AddRoutineActivity when FAB is clicked
        addWorkoutRoutineFab = findViewById(R.id.addWorkoutRoutineFab);
        addWorkoutRoutineFab.setOnClickListener(view -> {
            Intent intent = new Intent(this, AddRoutineActivity.class);
            addRoutineLauncher.launch(intent);
        });

        // Workout routine recycler view setup
        recyclerView = findViewById(R.id.workoutRoutinesRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        workoutRoutineList = new ArrayList<>();

        // Open ExerciseActivity when any routine is clicked
        adapter = new WorkoutRoutineAdapter(workoutRoutineList, routine -> {
            Intent intent = new Intent(DashboardActivity.this,
                    ExerciseActivity.class);
            intent.putExtra("ROUTINE_ID", routine.getId());
            intent.putExtra("ROUTINE_TITLE", routine.getTitle());
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        // Implement swipe gestures
        ItemTouchHelper.SimpleCallback itemTouchHelperCallback =
                new ItemTouchHelper.SimpleCallback(0,
                        ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

                    // no drag and drop
                    @Override
                    public boolean onMove(@NonNull RecyclerView recyclerView,
                                          @NonNull RecyclerView.ViewHolder viewHolder,
                                          @NonNull RecyclerView.ViewHolder target) {
                        return false;
                    }

                    // Actions based on left and right swipes
                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                        int position = viewHolder.getAdapterPosition();
                        WorkoutRoutine routine = workoutRoutineList.get(position);

                        if (direction == ItemTouchHelper.RIGHT) {
                            markRoutineCompleted(routine, position);
                        } else if (direction == ItemTouchHelper.LEFT) {
                            deleteRoutine(routine, position);
                        }
                    }
                };

        // Attach ItemTouchHelper to recycler view
        new ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(recyclerView);

        // Load workout routines
        loadWorkoutRoutines();

        // Long press gesture event listener
        workoutRoutineTitle.setOnLongClickListener(v -> {
            showResetDialog();
            return true;
        });

        // Logout
        logoutBtn = findViewById(R.id.logOutMenuItem);
        logoutBtn.setOnClickListener(view -> {
            userLogout();
        });
    }

    // Method to load default workout routines from Firestore
    private void loadWorkoutRoutines() {

        CollectionReference userRoutinesRef =
                db.collection("users")
                        .document(userId)
                        .collection("workout_routines");

        userRoutinesRef.get().addOnSuccessListener(snapshot -> {

            if (snapshot.isEmpty()) {
                seedDefaultRoutines(userRoutinesRef);
            } else {
                fetchUserRoutines(userRoutinesRef);
            }
        });
    }

    // Method to fetch user routines
    private void fetchUserRoutines(CollectionReference ref) {
        ref.get().addOnSuccessListener(query -> {
            workoutRoutineList.clear();

            for (DocumentSnapshot doc : query) {
                WorkoutRoutine routine = doc.toObject(WorkoutRoutine.class);
                if (routine != null) {
                    routine.setId(doc.getId());
                    workoutRoutineList.add(routine);
                }
            }
            adapter.notifyDataSetChanged();
        });
    }

    // Method to seed default routines
    private void seedDefaultRoutines(CollectionReference userRoutinesRef) {

        db.collection("default_workout_routines")
                .get()
                .addOnSuccessListener(defaults -> {

                    for (DocumentSnapshot routineDoc : defaults) {

                        WorkoutRoutine routine = routineDoc.toObject(WorkoutRoutine.class);
                        if (routine == null) continue;

                        String routineId = routineDoc.getId();

                        // Copy routine
                        userRoutinesRef.document(routineId).set(routine);

                        // Copy exercises
                        routineDoc.getReference()
                                .collection("exercises")
                                .get()
                                .addOnSuccessListener(exercises -> {
                                    for (DocumentSnapshot exDoc : exercises) {
                                        userRoutinesRef.document(routineId)
                                                .collection("exercises")
                                                .document(exDoc.getId())
                                                .set(exDoc.getData());
                                    }
                                });
                    }

                    // Reload after seeding
                    fetchUserRoutines(userRoutinesRef);
                });
    }

    // Method to mark workout routine as completed
    private void markRoutineCompleted(WorkoutRoutine routine, int position) {
        db.collection("users")
                .document(userId)
                .collection("workout_routines")
                .document(routine.getId())
                .update("isCompleted", true)
                .addOnSuccessListener(aVoid -> {
                    routine.setIsCompleted(true);
                    adapter.notifyItemChanged(position);
                });
    }

    // Method to delete workout routine
    private void deleteRoutine(WorkoutRoutine routine, int position) {
        db.collection("users")
                .document(userId)
                .collection("workout_routines")
                .document(routine.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    workoutRoutineList.remove(position);
                    adapter.notifyItemRemoved(position);
                });
    }

    // Listen shake sensor change events
    private final SensorEventListener shakeListener = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {

            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            float acceleration =
                    (float) Math.sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH;

            long now = System.currentTimeMillis();

            if (acceleration > SHAKE_THRESHOLD && now - lastShakeTime > SHAKE_DELAY) {
                lastShakeTime = now;
                showResetDialog();
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {}
    };

    // Register sensor if active
    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(
                    shakeListener,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_UI
            );
        }
    }

    // Unregister sensor if inactive
    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(shakeListener);
    }

    // Method to reset all workout routines on shake event
    private void resetAllWorkouts() {
        db.collection("users")
                .document(userId)
                .collection("workout_routines")
                .get()
                .addOnSuccessListener(routines -> {

                    for (DocumentSnapshot routine : routines) {
                        routine.getReference().update("isCompleted", false);

                        routine.getReference()
                                .collection("exercises")
                                .get()
                                .addOnSuccessListener(exercises -> {
                                    for (DocumentSnapshot ex : exercises) {
                                        ex.getReference().update("isCompleted", false);
                                    }
                                });
                    }

                    // Delay reload time
                    recyclerView.postDelayed(this::loadWorkoutRoutines, 300);
                });
    }

    // Method to show reset dialog box
    private void showResetDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Reset workouts?")
                .setMessage("This will mark all exercises as incomplete.")
                .setPositiveButton("Reset", (d, i) -> resetAllWorkouts())
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Method to log user out and end tasks
    private void userLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Log out?")
                .setMessage("You will be returned to the home screen.")
                .setPositiveButton("Log out", (d, i) -> {
                    FirebaseAuth.getInstance().signOut();
                    Intent intent = new Intent(this, HomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}