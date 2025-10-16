package com.example.demosecurity.api;

import com.example.demosecurity.api.model.ForgotPasswordRequest;
import com.example.demosecurity.api.model.ForgotPasswordResponse;
import com.example.demosecurity.api.model.LoginRequest;
import com.example.demosecurity.api.model.LoginResponse;
import com.example.demosecurity.api.model.RegisterRequest;
import com.example.demosecurity.api.model.RegisterResponse;
import com.example.demosecurity.api.model.ResetPasswordRequest;
import com.example.demosecurity.api.model.ResetPasswordResponse;
import com.example.demosecurity.api.model.UserProfileResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ApiService {

    @POST("api/Users/login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);

    @POST("api/Users/customer/signup")
    Call<RegisterResponse> register(@Body RegisterRequest registerRequest);

    @POST("api/Users/forgot-password")
    Call<ForgotPasswordResponse> forgotPassword(@Body ForgotPasswordRequest forgotPasswordRequest);

    @POST("api/Users/reset-password")
    Call<ResetPasswordResponse> resetPassword(@Body ResetPasswordRequest resetPasswordRequest);

    @GET("api/Users/profile")
    Call<UserProfileResponse> getUserProfile(@Header("Authorization") String authorization);
}
