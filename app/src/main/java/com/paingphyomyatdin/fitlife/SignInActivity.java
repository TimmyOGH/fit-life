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
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SignInActivity extends AppCompatActivity {

    private TextInputEditText emailEdt, passwordEdt;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    TextView signInLinkTxt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_in);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Switch to CreateAccountActivity
        signInLinkTxt = findViewById(R.id.signInLinkTxt);
        signInLinkTxt.setOnClickListener(view -> {
            startActivity(new Intent(this, CreateAccountActivity.class));
        });

        // Inputs
        emailEdt = findViewById(R.id.SignInEmailEdt);
        passwordEdt = findViewById(R.id.SignInPasswordEdt);

        // Button
        MaterialButton signInLogInBtn = findViewById(R.id.SignInLogInBtn);
        signInLogInBtn.setOnClickListener(view -> signIn());

        // Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Firestore
        db = FirebaseFirestore.getInstance();
    }

    // Method to sign user in
    private void signIn() {

        String email = Objects.requireNonNull(emailEdt.getText()).toString().trim();
        String password = Objects.requireNonNull(passwordEdt.getText()).toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email and password are required",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user == null) return;

                        String uid = user.getUid();

                        // Create user document if it doesn't exist
                        Map<String, Object> userData = new HashMap<>();
                        userData.put("email", user.getEmail());
                        userData.put("displayName", user.getDisplayName());

                        db.collection("users")
                                .document(uid)
                                .set(userData, com.google.firebase.firestore.SetOptions.merge())
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(this, "Sign in successful",
                                            Toast.LENGTH_SHORT).show();

                                    startActivity(
                                            new Intent(this, DashboardActivity.class)
                                    );
                                    finish();
                                });
                    } else {
                        Toast.makeText(this,
                                "Sign in failed: " +
                                        Objects.requireNonNull(task.getException()).getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}