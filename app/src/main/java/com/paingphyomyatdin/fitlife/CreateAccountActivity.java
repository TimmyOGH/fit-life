package com.paingphyomyatdin.fitlife;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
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
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

import java.util.Objects;

public class CreateAccountActivity extends AppCompatActivity {

    private TextInputEditText displayNameEdt, emailEdt, passwordEdt;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    TextView createAccLinkTxt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_account);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Switch to SignInActivity Screen when createAccLinkTxt is clicked
        createAccLinkTxt = findViewById(R.id.createAccLinkTxt);
        createAccLinkTxt.setOnClickListener(view -> {
            Intent intent = new Intent(CreateAccountActivity.this,
                    SignInActivity.class);
            startActivity(intent);
        });

        // Inputs
        displayNameEdt = findViewById(R.id.CreateAccDisplayNameEdt);
        emailEdt = findViewById(R.id.CreateAccEmailEdt);
        passwordEdt = findViewById(R.id.CreateAccPasswordEdt);

        // Button
        MaterialButton createAccSignUpBtn = findViewById(R.id.createAccSignUpBtn);
        createAccSignUpBtn.setOnClickListener(view -> createAccount());

        // Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Firestore
        db = FirebaseFirestore.getInstance();
    }

    // Method to create user account
    private void createAccount() {
        // Get input texts
        String name = Objects.requireNonNull(displayNameEdt.getText()).toString().trim();
        String email = Objects.requireNonNull(emailEdt.getText()).toString().trim();
        String password = Objects.requireNonNull(passwordEdt.getText()).toString().trim();

        // Check if inputs are empty
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "All fields are required",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if password has minimum 6 chars
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Create user in Firebase
        mAuth.createUserWithEmailAndPassword(email, password)
                // Listen for completion
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Get created user
                        FirebaseUser user = mAuth.getCurrentUser();

                        // Set display name
                        if (user != null) {
                            String uid = user.getUid();

                            // Update display name in Auth
                            if (!name.isEmpty()) {
                                UserProfileChangeRequest profileUpdates =
                                        new UserProfileChangeRequest.Builder()
                                                .setDisplayName(name)
                                                .build();

                                // Save display name to Firebase
                                user.updateProfile(profileUpdates);
                            }

                            // Create Firestore user document
                            Map<String, Object> userData = new HashMap<>();
                            userData.put("displayName", name);
                            userData.put("email", email);

                            db.collection("users")
                                    .document(uid)
                                    .set(userData)
                                    .addOnSuccessListener(unused -> {
                                        Toast.makeText(this,
                                                "FitLife account created successfully",
                                                Toast.LENGTH_SHORT).show();

                                        startActivity(new Intent(this,
                                                SignInActivity.class));
                                        finish();
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(this,
                                                    "Failed to save user data",
                                                    Toast.LENGTH_LONG).show());
                        }
                    }
                });
    }
}