package com.example.Doctor_projects.model;

public class SlotDTO {
	String date;
    public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}
	public String getTime() {
		return time;
	}
	public void setTime(String time) {
		this.time = time;
	}
	public int getDuration() {
		return duration;
	}
	public void setDuration(int duration) {
		this.duration = duration;
	}
	public SlotDTO(String date, String time, int duration) {
		super();
		this.date = date;
		this.time = time;
		this.duration = duration;
	}
	String time;
    int duration;

}
