package com.example.adminpanelapp;

public class Slot {
    public Long id;
    public String date;
    public String start;
    public String end;
    public String student;
    public String instructor;
    public String status;
    /*
    public Slot(String date, String start, String end, String student, String instructor, String status){
        this.date=date;
        this.start=start;
        this.end = end;
        this.student  = student;
        this.instructor = instructor;
        this.status = status;
    }


    public Slot(String date, String start, String end, String student){
        this.student = student;
        this.date = date;
        this.start = start;
        this.end = end;
    }*/
    public Slot(Long id, String date, String start, String end, String student, String status){
        this.id = id;
        this.date = date;
        this.start = start;
        this.end = end;
        this.student = student;
        this.status = status;
    }

    public boolean isFree(){
        return student==null || student.trim().isEmpty();
    }
}
