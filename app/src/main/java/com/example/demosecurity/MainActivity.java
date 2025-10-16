package com.example.demosecurity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.demosecurity.api.ApiClient;
import com.example.demosecurity.api.model.UserProfileResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private TextView tvUserName, tvEmail, tvPhoneNumber, tvRole, tvEmailStatus;
    private MaterialCardView cardProfile;
    private MaterialButton btnLogout;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Initialize views
        tvUserName = findViewById(R.id.tvUserName);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhoneNumber = findViewById(R.id.tvPhoneNumber);
        tvRole = findViewById(R.id.tvRole);
        tvEmailStatus = findViewById(R.id.tvEmailStatus);
        cardProfile = findViewById(R.id.cardProfile);
        btnLogout = findViewById(R.id.btnLogout);

        // Get shared preferences
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // Get username and tokens from intent or shared preferences
        String username = getIntent().getStringExtra("username");
        String accessToken = getIntent().getStringExtra("accessToken");
        String refreshToken = getIntent().getStringExtra("refreshToken");

        if (username != null && !username.isEmpty()) {
            tvUserName.setText(username);
            // Save to shared preferences
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("username", username);
            editor.putString("accessToken", accessToken);
            editor.putString("refreshToken", refreshToken);
            editor.putBoolean("isLoggedIn", true);
            editor.apply();
        } else {
            // Load from shared preferences
            username = sharedPreferences.getString("username", "User");
            accessToken = sharedPreferences.getString("accessToken", null);
            tvUserName.setText(username);

            // Load cached user data
            loadCachedUserData();
        }

        // Fetch user profile from API
        if (accessToken != null && !accessToken.isEmpty()) {
            fetchUserProfile(accessToken);
        }

        // Profile card click
        cardProfile.setOnClickListener(v -> {
            // TODO: Navigate to Profile Activity
            // Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            // startActivity(intent);
        });

        // Logout button click
        btnLogout.setOnClickListener(v -> handleLogout());
    }

    private void loadCachedUserData() {
        String email = sharedPreferences.getString("email", "N/A");
        String phoneNumber = sharedPreferences.getString("phoneNumber", "N/A");
        String role = sharedPreferences.getString("role", "N/A");
        boolean emailConfirmed = sharedPreferences.getBoolean("emailConfirmed", false);

        tvEmail.setText(email);
        tvPhoneNumber.setText(phoneNumber);
        tvRole.setText(role);
        tvEmailStatus.setText(emailConfirmed ? "Verified" : "Not Verified");
        tvEmailStatus.setTextColor(emailConfirmed ? 0xFF4CAF50 : 0xFFF44336);
    }

    private void fetchUserProfile(String accessToken) {
        // Create authorization header with Bearer token
        String authHeader = "Bearer " + accessToken;

        // Make API call
        Call<UserProfileResponse> call = ApiClient.getApiService().getUserProfile(authHeader);
        call.enqueue(new Callback<UserProfileResponse>() {
            @Override
            public void onResponse(Call<UserProfileResponse> call, Response<UserProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserProfileResponse profileResponse = response.body();

                    if (profileResponse.isSuccess() && profileResponse.getData() != null) {
                        UserProfileResponse.UserData userData = profileResponse.getData();

                        // Update username with full name
                        String fullName = userData.getFullName();
                        tvUserName.setText(fullName);

                        // Update all user information fields
                        tvEmail.setText(userData.getEmail());
                        tvPhoneNumber.setText(userData.getPhoneNumber() != null ? userData.getPhoneNumber() : "N/A");
                        tvRole.setText(userData.getRole());

                        // Update email status
                        boolean isVerified = userData.isEmailConfirmed();
                        tvEmailStatus.setText(isVerified ? "Verified" : "Not Verified");
                        tvEmailStatus.setTextColor(isVerified ? 0xFF4CAF50 : 0xFFF44336);

                        // Save user data to shared preferences
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("username", fullName);
                        editor.putString("firstName", userData.getFirstName());
                        editor.putString("lastName", userData.getLastName());
                        editor.putString("email", userData.getEmail());
                        editor.putString("phoneNumber", userData.getPhoneNumber());
                        editor.putString("userId", userData.getId());
                        editor.putString("role", userData.getRole());
                        editor.putBoolean("emailConfirmed", userData.isEmailConfirmed());
                        editor.apply();
                    }
                } else {
                    // Handle error - possibly token expired
                    if (response.code() == 401) {
                        // Token expired or invalid, logout user
                        Toast.makeText(MainActivity.this, "Session expired. Please login again.", Toast.LENGTH_SHORT).show();
                        handleLogout();
                    }
                }
            }

            @Override
            public void onFailure(Call<UserProfileResponse> call, Throwable t) {
                // Network error - show cached username
                // User can still use the app with cached data
                Toast.makeText(MainActivity.this, "Failed to load profile. Using cached data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleLogout() {
        // Clear shared preferences
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        // Navigate to Login Activity
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
