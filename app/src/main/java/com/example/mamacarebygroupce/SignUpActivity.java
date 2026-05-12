package com.example.mamacarebygroupce;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SignUpActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Link back to Login Screen
        TextView loginLink = findViewById(R.id.loginLink);
        loginLink.setOnClickListener(v -> {
            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            startActivity(intent);
            finish(); // Close sign up so back button doesn't loop
        });

        // Create Account Button Logic (Placeholder)
        findViewById(R.id.createAccountBtn).setOnClickListener(v -> {
            // Logic for creating account goes here (e.g., Firebase or API call)
        });
    }
}