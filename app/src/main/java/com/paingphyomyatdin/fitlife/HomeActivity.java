package com.paingphyomyatdin.fitlife;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class HomeActivity extends AppCompatActivity {

    MaterialButton createAccBtn, signInBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Switch to CreateAccountActivity Screen when createAccBtn is clicked
        createAccBtn = findViewById(R.id.createAccBtn);
        createAccBtn.setOnClickListener(view -> {
            startActivity(new Intent(this, CreateAccountActivity.class));
        });

        // Switch to SignInActivity Screen when signInBtn is clicked
        signInBtn = findViewById(R.id.signInBtn);
        signInBtn.setOnClickListener(view -> {
            startActivity(new Intent(this, SignInActivity.class));
        });
    }
}