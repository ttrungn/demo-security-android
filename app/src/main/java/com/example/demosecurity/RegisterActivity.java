package com.example.demosecurity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.demosecurity.api.ApiClient;
import com.example.demosecurity.api.model.RegisterRequest;
import com.example.demosecurity.api.model.RegisterResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword, etConfirmPassword, etFirstName, etLastName, etPhoneNumber;
    private MaterialButton btnSignUp;
    private TextView tvSignIn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        // Initialize views
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        btnSignUp = findViewById(R.id.btnSignUp);
        tvSignIn = findViewById(R.id.tvSignIn);

        // Sign Up button click listener
        btnSignUp.setOnClickListener(v -> handleSignUp());

        // Navigate to Login Activity
        tvSignIn.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void handleSignUp() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String phoneNumber = etPhoneNumber.getText().toString().trim();

        // Validate fields
        if (firstName.isEmpty()) {
            etFirstName.setError("First name is required");
            etFirstName.requestFocus();
            return;
        }

        if (lastName.isEmpty()) {
            etLastName.setError("Last name is required");
            etLastName.requestFocus();
            return;
        }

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

        if (phoneNumber.isEmpty()) {
            etPhoneNumber.setError("Phone number is required");
            etPhoneNumber.requestFocus();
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

        if (confirmPassword.isEmpty()) {
            etConfirmPassword.setError("Please confirm your password");
            etConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        // Call registration API
        registerUser(email, password, confirmPassword, firstName, lastName, phoneNumber);
    }

    private void registerUser(String email, String password, String confirmPassword,
                             String firstName, String lastName, String phoneNumber) {
        // Disable button and show loading
        btnSignUp.setEnabled(false);
        btnSignUp.setText("Signing up...");

        // Create registration request
        RegisterRequest registerRequest = new RegisterRequest(
                email, password, confirmPassword, firstName, lastName, phoneNumber
        );

        // Make API call
        Call<RegisterResponse> call = ApiClient.getApiService().register(registerRequest);
        call.enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                // Re-enable button
                btnSignUp.setEnabled(true);
                btnSignUp.setText("SIGN UP");

                if (response.isSuccessful() && response.body() != null) {
                    RegisterResponse registerResponse = response.body();

                    if (registerResponse.isSuccess()) {
                        // Registration successful
                        String message = registerResponse.getMessage();
                        if (message == null || message.isEmpty()) {
                            message = "Registration successful! Please check your email.";
                        }
                        Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_LONG).show();

                        // Navigate to Login Activity
                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                        intent.putExtra("email", email); // Pre-fill email in login page
                        startActivity(intent);
                        finish();
                    } else {
                        // Registration failed with message from server
                        String message = registerResponse.getMessage();
                        if (message == null || message.isEmpty()) {
                            message = "Registration failed. Please try again.";
                        }
                        Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // HTTP error
                    String errorMessage = "Registration failed. Please try again.";
                    if (response.code() == 400) {
                        errorMessage = "Invalid registration data. Please check your input.";
                    } else if (response.code() == 409) {
                        errorMessage = "Email already exists. Please use a different email.";
                    } else if (response.code() >= 500) {
                        errorMessage = "Server error. Please try again later.";
                    }
                    Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RegisterResponse> call, Throwable t) {
                // Re-enable button
                btnSignUp.setEnabled(true);
                btnSignUp.setText("SIGN UP");

                // Network error
                String errorMessage = "Network error. Please check your connection.";
                if (t.getMessage() != null) {
                    errorMessage = t.getMessage();
                }
                Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }
}
