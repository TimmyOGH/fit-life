package com.paingphyomyatdin.fitlife;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class AddRoutineActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1001;
    ImageView backBtnFromAddRoutine;
    TextInputEditText routineTitleEditTxt;
    ImageView previewImage;
    ImageView editImage;
    LinearLayout loadingOverlay;
    boolean isUploading = false;
    MaterialButton saveBtn;
    Uri imageUri;
    FirebaseFirestore db;
    FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_routine);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Switch to DashboardActivity when back btn is clicked
        backBtnFromAddRoutine = findViewById(R.id.backBtnFromAddRoutine);
        backBtnFromAddRoutine.setOnClickListener(v -> finish());

        // Block backing if upload isn't finished yet
        backBtnFromAddRoutine.setOnClickListener(v -> {
            if (!isUploading) finish();
        });

        // Initialize
        loadingOverlay = findViewById(R.id.loadingOverlay);
        routineTitleEditTxt = findViewById(R.id.routineTitleEditTxt);
        previewImage = findViewById(R.id.previewImage);
        editImage = findViewById(R.id.editImage);
        saveBtn = findViewById(R.id.saveNewRoutineBtn);

        db = FirebaseFirestore.getInstance();

        // Get current user from Firebase Auth
        user = FirebaseAuth.getInstance().getCurrentUser();

        // Listen for click events on previewImage and saveBtn
        previewImage.setOnClickListener(v -> pickImage());
        saveBtn.setOnClickListener(v -> saveRoutine());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // Pick image from gallery
    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    // Set image data to preview image
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            imageUri = data.getData();
            previewImage.setImageURI(imageUri);
        }
    }

    // Method to save workout routine
    private void saveRoutine() {

        String title = Objects.requireNonNull(routineTitleEditTxt.getText()).toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Routine title is required",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading overlay
        isUploading = true;
        loadingOverlay.setVisibility(View.VISIBLE);

        if (user == null) return;

        Map<String, Object> routine = new HashMap<>();
        routine.put("title", title);
        routine.put("isCompleted", false);

        db.collection("users")
                .document(user.getUid())
                .collection("workout_routines")
                .add(routine)
                .addOnSuccessListener(docRef -> {

                    if (imageUri != null) {
                        uploadRoutineImage(docRef.getId());
                    } else {
                        finishUpload();
                    }

                    setResult(RESULT_OK);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to save routine",
                                Toast.LENGTH_SHORT).show()
                );
    }

    // Method to upload routine image to Firebase Storage
    private void uploadRoutineImage(String routineId) {

        StorageReference imageRef = FirebaseStorage.getInstance()
                .getReference("users")
                .child(user.getUid())
                .child("routine_images")
                .child(routineId + ".jpg");

        imageRef.putFile(imageUri)
                .continueWithTask(task -> imageRef.getDownloadUrl())
                .addOnSuccessListener(uri -> {

                    db.collection("users")
                            .document(user.getUid())
                            .collection("workout_routines")
                            .document(routineId)
                            .update("imageUrl", uri.toString())
                            .addOnSuccessListener(v -> finishUpload());
                })
                .addOnFailureListener(e -> {
                    isUploading = false;
                    loadingOverlay.setVisibility(View.GONE);
                    Toast.makeText(this, "Image upload failed",
                            Toast.LENGTH_SHORT).show();
                });
    }

    // Method to reset flags after finished upload
    private void finishUpload() {
        isUploading = false;
        loadingOverlay.setVisibility(View.GONE);
        Toast.makeText(this, "Workout routine saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}