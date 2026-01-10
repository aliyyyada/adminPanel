package com.example.adminpanelapp.dto;

public class MeResponse {
    public long userId;
    public String role;

    public String lastName;
    public String firstName;
    public String patronymic;

    public String phoneNumber;

    public String fullName() {
        String ln = lastName == null ? "" : lastName.trim();
        String fn = firstName == null ? "" : firstName.trim();
        String pn = patronymic == null ? "" : patronymic.trim();
        return (ln + " " + fn + " " + pn).trim();
    }
}
