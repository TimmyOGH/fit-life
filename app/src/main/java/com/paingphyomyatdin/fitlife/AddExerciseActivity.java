package com.paingphyomyatdin.fitlife;

import android.content.Intent;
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

public class AddExerciseActivity extends AppCompatActivity {

    ImageView backBtn;
    TextInputEditText addNameEditTxt, addSetsEditTxt, addRepsEditTxt,
            addEquipmentEditTxt, addInstructionEditTxt;
    MaterialButton addExercisesBtn;
    FirebaseFirestore db;
    FirebaseUser user;
    String routineId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_exercise);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Go back to ExerciseActivity when back btn is clicked
        backBtn = findViewById(R.id.backBtnFromAddExercise);
        backBtn.setOnClickListener(v -> finish());

        // Get passed routine id
        routineId = getIntent().getStringExtra("ROUTINE_ID");
        if (routineId == null) {
            Toast.makeText(this, "Invalid routine", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Edit Texts
        addNameEditTxt = findViewById(R.id.addNameEditTxt);
        addSetsEditTxt = findViewById(R.id.addSetsEditTxt);
        addRepsEditTxt = findViewById(R.id.addRepsEditTxt);
        addEquipmentEditTxt = findViewById(R.id.addEquipmentEditTxt);
        addInstructionEditTxt = findViewById(R.id.addInstructionEditTxt);

        db = FirebaseFirestore.getInstance();

        // Get current user
        user = FirebaseAuth.getInstance().getCurrentUser();

        // Add exercise when save btn is clicked
        addExercisesBtn = findViewById(R.id.addExercisesBtn);
        addExercisesBtn.setOnClickListener(v -> saveExercise());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // Method to save exercise to Firestore
    private void saveExercise() {

        String name = Objects.requireNonNull(addNameEditTxt.getText()).toString().trim();
        String setsStr = Objects.requireNonNull(addSetsEditTxt.getText()).toString().trim();
        String repsStr = Objects.requireNonNull(addRepsEditTxt.getText()).toString().trim();
        String equipment = Objects.requireNonNull(addEquipmentEditTxt.getText()).toString().trim();
        String instruction = Objects.requireNonNull(addInstructionEditTxt.getText()).
                toString().trim();

        if (name.isEmpty() || setsStr.isEmpty() || repsStr.isEmpty()) {
            Toast.makeText(this, "Name, sets, and reps are required",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Parse to integer
        int sets = Integer.parseInt(setsStr);
        int reps = Integer.parseInt(repsStr);

        if (user == null) return;

        Map<String, Object> exercise = new HashMap<>();
        exercise.put("name", name);
        exercise.put("sets", sets);
        exercise.put("reps", reps);
        exercise.put("equipment", equipment);
        exercise.put("instruction", instruction);
        exercise.put("isCompleted", false);

        db.collection("users")
                .document(user.getUid())
                .collection("workout_routines")
                .document(routineId)
                .collection("exercises")
                .add(exercise)
                .addOnSuccessListener(docRef -> {
                    Toast.makeText(this, "Exercise added", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to add exercise",
                                Toast.LENGTH_SHORT).show()
                );
    }
}