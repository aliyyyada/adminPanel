package com.example.adminpanelapp.api;

import com.example.adminpanelapp.dto.CreateScheduleRequest;
import com.example.adminpanelapp.dto.InstructorMeResponse;
import com.example.adminpanelapp.dto.ScheduleSlotResponse;
import com.example.adminpanelapp.dto.StudentListItemResponse;
import com.example.adminpanelapp.dto.UpdateInstructorCarRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface InstructorApi {
    @GET("/api/instructor/students")
    Call<List<StudentListItemResponse>> getMyStudents(@Header("Authorization") String bearer);

    @GET("/api/instructor/me")
    Call<InstructorMeResponse> me(@Header("Authorization") String bearer);

    @PUT("/api/instructor/car")
    Call<InstructorMeResponse> updateCar(@Header("Authorization") String bearer, @Body UpdateInstructorCarRequest req);

    @GET("/api/instructor/schedule")
    Call<List<ScheduleSlotResponse>> getScheduleByDate(
            @Header("Authorization") String bearer,
            @Query("date") String date
    );

    @POST("/api/instructor/schedule")
    Call<ScheduleSlotResponse> createSlot(
            @Header("Authorization") String bearer,
            @Body CreateScheduleRequest req
    );

    @PUT("/api/instructor/schedule/{id}")
    Call<ScheduleSlotResponse> updateSlot(
            @Header("Authorization") String bearer,
            @Path("id") long id,
            @Body CreateScheduleRequest req
    );

    @DELETE("/api/instructor/schedule/{id}")
    Call<Void> deleteSlot(
            @Header("Authorization") String bearer,
            @Path("id") long id
    );

}