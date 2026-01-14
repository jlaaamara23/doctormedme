package com.example.Doctor_projects.model;


public class SlotWithDoctor {

    private String doctorId;
    private String doctorName;
    private String date;
    private String start;
    private String end;

    public SlotWithDoctor(
            String doctorId,
            String doctorName,
            String date,
            String start,
            String end
    ) {
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.date = date;
        this.start = start;
        this.end = end;
    }

    public String getDoctorId() { return doctorId; }
    public String getDoctorName() { return doctorName; }
    public String getDate() { return date; }
    public String getStart() { return start; }
    public String getEnd() { return end; }
}