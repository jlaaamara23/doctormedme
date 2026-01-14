package com.example.Doctor_projects.model;

public class SuggestedSlot {

    private String doctor;
    private String date;
    private String time;
    private int duration;

    public SuggestedSlot() {
    }

    public SuggestedSlot(String doctor, String date, String time, int duration) {
        this.doctor = doctor;
        this.date = date;
        this.time = time;
        this.duration = duration;
    }

    public String getDoctor() {
        return doctor;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public int getDuration() {
        return duration;
    }
}
