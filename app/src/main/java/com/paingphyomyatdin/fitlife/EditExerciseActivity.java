package com.paingphyomyatdin.fitlife;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class EditExerciseActivity extends AppCompatActivity {

    private TextInputEditText nameEdt, setsEdt, repsEdt, equipmentEdt, instructionEdt;
    private MaterialButton updateBtn;
    private ImageView backBtn;
    private String routineId, exerciseId;
    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_exercise);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firebase Auth
        FirebaseAuth mAuth = FirebaseAuth.getInstance();

        // Get current uid from Firebase Auth
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;
        userId = user.getUid();

        db = FirebaseFirestore.getInstance();

        // Views
        nameEdt = findViewById(R.id.editNameEditTxt);
        setsEdt = findViewById(R.id.editSetsEditTxt);
        repsEdt = findViewById(R.id.editRepsEditTxt);
        equipmentEdt = findViewById(R.id.editEquipmentEditTxt);
        instructionEdt = findViewById(R.id.editInstructionEditTxt);
        updateBtn = findViewById(R.id.editExercisesBtn);
        backBtn = findViewById(R.id.backBtnFromEditExercise);

        // Get intent data
        routineId = getIntent().getStringExtra("ROUTINE_ID");
        exerciseId = getIntent().getStringExtra("EXERCISE_ID");

        // Set carried exercise values to text boxes
        nameEdt.setText(getIntent().getStringExtra("NAME"));
        setsEdt.setText(String.valueOf(getIntent().getIntExtra("SETS", 0)));
        repsEdt.setText(String.valueOf(getIntent().getIntExtra("REPS", 0)));
        equipmentEdt.setText(getIntent().getStringExtra("EQUIPMENT"));
        instructionEdt.setText(getIntent().getStringExtra("INSTRUCTION"));

        // Go back to ExerciseActivity
        backBtn.setOnClickListener(v -> finish());

        // Update exercise on btn click
        updateBtn.setOnClickListener(v -> updateExercise());
    }

    // Method to update exercise in Firestore
    private void updateExercise() {

        // Get input values
        String name = Objects.requireNonNull(nameEdt.getText()).toString().trim();
        String setsStr = Objects.requireNonNull(setsEdt.getText()).toString().trim();
        String repsStr = Objects.requireNonNull(repsEdt.getText()).toString().trim();
        String equipment = Objects.requireNonNull(equipmentEdt.getText()).toString().trim();
        String instruction = Objects.requireNonNull(instructionEdt.getText()).toString().trim();

        if (name.isEmpty() || setsStr.isEmpty() || repsStr.isEmpty()
                || equipment.isEmpty() || instruction.isEmpty()) {
            Toast.makeText(this, "All exercise details are required",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Parse to integer
        int sets = Integer.parseInt(setsStr);
        int reps = Integer.parseInt(repsStr);

        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("sets", sets);
        updates.put("reps", reps);
        updates.put("equipment", equipment);
        updates.put("instruction", instruction);

        db.collection("users")
                .document(userId)
                .collection("workout_routines")
                .document(routineId)
                .collection("exercises")
                .document(exerciseId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Exercise updated",
                            Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Update failed",
                                Toast.LENGTH_SHORT).show()
                );
    }
}