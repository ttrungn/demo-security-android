package com.example.demosecurity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.demosecurity.api.ApiClient;
import com.example.demosecurity.api.model.ForgotPasswordRequest;
import com.example.demosecurity.api.model.ForgotPasswordResponse;
import com.example.demosecurity.api.model.ResetPasswordRequest;
import com.example.demosecurity.api.model.ResetPasswordResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputEditText etOtpCode, etNewPassword, etConfirmPassword;
    private MaterialButton btnConfirmReset;
    private TextView tvResendOtp, tvBackToLogin;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reset_password);

        // Get email from intent
        email = getIntent().getStringExtra("email");

        // Initialize views
        etOtpCode = findViewById(R.id.etOtpCode);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnConfirmReset = findViewById(R.id.btnConfirmReset);
        tvResendOtp = findViewById(R.id.tvResendOtp);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        // Confirm Reset button click
        btnConfirmReset.setOnClickListener(v -> handleConfirmReset());

        // Resend OTP click
        tvResendOtp.setOnClickListener(v -> handleResendOtp());

        // Back to Login
        tvBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void handleConfirmReset() {
        String otpCode = etOtpCode.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // Validate fields
        if (otpCode.isEmpty()) {
            etOtpCode.setError("OTP code is required");
            etOtpCode.requestFocus();
            return;
        }

        if (otpCode.length() < 4) {
            etOtpCode.setError("Please enter a valid OTP code");
            etOtpCode.requestFocus();
            return;
        }

        if (newPassword.isEmpty()) {
            etNewPassword.setError("New password is required");
            etNewPassword.requestFocus();
            return;
        }

        if (newPassword.length() < 6) {
            etNewPassword.setError("Password must be at least 6 characters");
            etNewPassword.requestFocus();
            return;
        }

        if (confirmPassword.isEmpty()) {
            etConfirmPassword.setError("Please confirm your password");
            etConfirmPassword.requestFocus();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        // Call reset password API
        resetPassword(email, otpCode, newPassword, confirmPassword);
    }

    private void resetPassword(String email, String otpCode, String newPassword, String confirmPassword) {
        // Disable button and show loading
        btnConfirmReset.setEnabled(false);
        btnConfirmReset.setText("Resetting...");

        // Create reset password request
        ResetPasswordRequest request = new ResetPasswordRequest(email, otpCode, newPassword, confirmPassword);

        // Make API call
        Call<ResetPasswordResponse> call = ApiClient.getApiService().resetPassword(request);
        call.enqueue(new Callback<ResetPasswordResponse>() {
            @Override
            public void onResponse(Call<ResetPasswordResponse> call, Response<ResetPasswordResponse> response) {
                // Re-enable button
                btnConfirmReset.setEnabled(true);
                btnConfirmReset.setText("CONFIRM RESET");

                if (response.isSuccessful() && response.body() != null) {
                    ResetPasswordResponse resetResponse = response.body();

                    if (resetResponse.isSuccess()) {
                        // Password reset successful
                        String message = resetResponse.getMessage();
                        if (message == null || message.isEmpty()) {
                            message = "Password has been reset successfully!";
                        }
                        Toast.makeText(ResetPasswordActivity.this, message, Toast.LENGTH_LONG).show();

                        // Navigate to Login Activity
                        Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        intent.putExtra("email", email); // Pre-fill email
                        startActivity(intent);
                        finish();
                    } else {
                        // Reset failed with message from server
                        String message = resetResponse.getMessage();
                        if (message == null || message.isEmpty()) {
                            message = "Password reset failed. Please try again.";
                        }
                        Toast.makeText(ResetPasswordActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // HTTP error
                    String errorMessage = "Password reset failed. Please try again.";
                    if (response.code() == 400) {
                        errorMessage = "Invalid OTP code or password. Please check your input.";
                    } else if (response.code() == 404) {
                        errorMessage = "User not found or OTP expired.";
                    } else if (response.code() >= 500) {
                        errorMessage = "Server error. Please try again later.";
                    }
                    Toast.makeText(ResetPasswordActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResetPasswordResponse> call, Throwable t) {
                // Re-enable button
                btnConfirmReset.setEnabled(true);
                btnConfirmReset.setText("CONFIRM RESET");

                // Network error
                String errorMessage = "Network error. Please check your connection.";
                if (t.getMessage() != null) {
                    errorMessage = t.getMessage();
                }
                Toast.makeText(ResetPasswordActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void handleResendOtp() {
        if (email == null || email.isEmpty()) {
            Toast.makeText(this, "Email not found. Please try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Disable resend link temporarily
        tvResendOtp.setEnabled(false);
        Toast.makeText(this, "Sending OTP...", Toast.LENGTH_SHORT).show();

        // Call forgot password API to resend OTP
        Call<ForgotPasswordResponse> call = ApiClient.getApiService().forgotPassword(new ForgotPasswordRequest(email));
        call.enqueue(new Callback<ForgotPasswordResponse>() {
            @Override
            public void onResponse(Call<ForgotPasswordResponse> call, Response<ForgotPasswordResponse> response) {
                // Re-enable resend link
                tvResendOtp.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    ForgotPasswordResponse otpResponse = response.body();
                    if (otpResponse.isSuccess()) {
                        String message = otpResponse.getMessage();
                        if (message == null || message.isEmpty()) {
                            message = "OTP resent to " + email;
                        }
                        Toast.makeText(ResetPasswordActivity.this, message, Toast.LENGTH_SHORT).show();
                    } else {
                        String message = otpResponse.getMessage();
                        if (message == null || message.isEmpty()) {
                            message = "Failed to resend OTP. Please try again.";
                        }
                        Toast.makeText(ResetPasswordActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // HTTP error
                    String errorMessage = "Failed to resend OTP. Please try again.";
                    if (response.code() == 404) {
                        errorMessage = "Email not found. Please check your email address.";
                    } else if (response.code() >= 500) {
                        errorMessage = "Server error. Please try again later.";
                    }
                    Toast.makeText(ResetPasswordActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ForgotPasswordResponse> call, Throwable t) {
                // Re-enable resend link
                tvResendOtp.setEnabled(true);

                // Network error
                String errorMessage = "Network error. Please check your connection.";
                if (t.getMessage() != null) {
                    errorMessage = t.getMessage();
                }
                Toast.makeText(ResetPasswordActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }
}
