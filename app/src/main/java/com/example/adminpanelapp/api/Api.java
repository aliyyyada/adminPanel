package com.example.adminpanelapp.api;

import com.example.adminpanelapp.dto.AuthResponse;
import com.example.adminpanelapp.dto.LoginRequest;
import com.example.adminpanelapp.dto.MeResponse;
import com.example.adminpanelapp.dto.RegisterRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

/*
public interface Api {
    @POST("api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest req);

    @POST("api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest req);

    @POST("api/auth/logout")
    Call<Void> logout(@Header("X-Auth-Token") String token);

    @GET("api/me")
    Call <MeResponse> me();
}
*/
public interface Api {
    @POST("api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest req);

    @POST("api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest req);

    @GET("/api/me")
    Call<MeResponse> me(@Header("Authorization") String bearer);
}
