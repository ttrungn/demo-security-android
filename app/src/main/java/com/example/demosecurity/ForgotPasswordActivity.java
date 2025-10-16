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
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private MaterialButton btnResetPassword;
    private TextView tvBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);

        // Initialize views
        etEmail = findViewById(R.id.etEmail);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        // Reset Password button click listener
        btnResetPassword.setOnClickListener(v -> handleResetPassword());

        // Back to Login
        tvBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(ForgotPasswordActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void handleResetPassword() {
        String email = etEmail.getText().toString().trim();

        // Validate email field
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

        // Call send OTP API
        sendOtpToEmail(email);
    }

    private void sendOtpToEmail(String email) {
        // Disable button and show loading
        btnResetPassword.setEnabled(false);
        btnResetPassword.setText("Sending...");

        Call<ForgotPasswordResponse> call = ApiClient.getApiService().forgotPassword(new ForgotPasswordRequest(email));
        call.enqueue(new Callback<ForgotPasswordResponse>() {
            @Override
            public void onResponse(Call<ForgotPasswordResponse> call, Response<ForgotPasswordResponse> response) {
                btnResetPassword.setEnabled(true);
                btnResetPassword.setText("RESET PASSWORD");

                if (response.isSuccessful() && response.body() != null) {
                    ForgotPasswordResponse otpResponse = response.body();
                    if (otpResponse.isSuccess()) {
                        Toast.makeText(ForgotPasswordActivity.this,
                            "OTP sent to " + email, Toast.LENGTH_SHORT).show();

                        // Navigate to Reset Password Activity
                        Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
                        intent.putExtra("email", email);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(ForgotPasswordActivity.this,
                            otpResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(ForgotPasswordActivity.this,
                        "Failed to send OTP. Please try again.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ForgotPasswordResponse> call, Throwable t) {
                btnResetPassword.setEnabled(true);
                btnResetPassword.setText("RESET PASSWORD");
                Toast.makeText(ForgotPasswordActivity.this,
                    "Network error. Please check your connection.", Toast.LENGTH_LONG).show();
            }
        });
    }
}
