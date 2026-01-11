package com.example.adminpanelapp.dto;

public class CreateScheduleRequest {
    public String date;
    public String startTime;
    public String endTime;

    public CreateScheduleRequest(String d, String s, String e) {
        date = d;
        startTime = s;
        endTime = e;
    }
}
