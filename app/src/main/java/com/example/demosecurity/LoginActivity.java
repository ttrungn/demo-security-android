package com.example.demosecurity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.demosecurity.api.ApiClient;
import com.example.demosecurity.api.model.LoginRequest;
import com.example.demosecurity.api.model.LoginResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private TextView tvSignUp;
    private TextView forgotPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnSignIn;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // Initialize views
        tvSignUp = findViewById(R.id.tvSignUp);
        forgotPassword = findViewById(R.id.forgotPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnSignIn = findViewById(R.id.btnSignIn);

        // Pre-fill email if coming from registration
        String email = getIntent().getStringExtra("email");
        if (email != null && !email.isEmpty()) {
            etEmail.setText(email);
            etPassword.requestFocus(); // Focus on password field
        }

        // Sign In button click
        btnSignIn.setOnClickListener(v -> handleSignIn());

        // Navigate to Register Activity
        tvSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // Navigate to Forgot Password Activity
        forgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }

    private void handleSignIn() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validate fields
        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        // Call login API
        loginUser(email, password);
    }

    private void loginUser(String email, String password) {
        // Disable button and show loading
        btnSignIn.setEnabled(false);
        btnSignIn.setText("Signing in...");

        // Create login request
        LoginRequest loginRequest = new LoginRequest(email, password);

        // Make API call
        Call<LoginResponse> call = ApiClient.getApiService().login(loginRequest);
        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                // Re-enable button
                btnSignIn.setEnabled(true);
                btnSignIn.setText("SIGN IN");

                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();

                    if (loginResponse.isSuccess() && loginResponse.getData() != null) {
                        // Login successful
                        Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                        // Get tokens from response
                        String accessToken = loginResponse.getData().getAccessToken();
                        String refreshToken = loginResponse.getData().getRefreshToken();

                        // Use email as username for now
                        String username = email;

                        // Navigate to MainActivity
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.putExtra("username", username);
                        intent.putExtra("accessToken", accessToken);
                        intent.putExtra("refreshToken", refreshToken);
                        startActivity(intent);
                        finish();
                    } else {
                        // Login failed with message from server
                        String message = loginResponse.getMessage();
                        if (message == null || message.isEmpty()) {
                            message = "Login failed. Please check your credentials.";
                        }
                        Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // HTTP error
                    String errorMessage = "Login failed. Please try again.";
                    if (response.code() == 401) {
                        errorMessage = "Invalid email or password.";
                    } else if (response.code() >= 500) {
                        errorMessage = "Server error. Please try again later.";
                    }
                    Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                // Re-enable button
                btnSignIn.setEnabled(true);
                btnSignIn.setText("SIGN IN");

                // Network error
                String errorMessage = "Network error. Please check your connection.";
                if (t.getMessage() != null) {
                    errorMessage = t.getMessage();
                }
                Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }
}