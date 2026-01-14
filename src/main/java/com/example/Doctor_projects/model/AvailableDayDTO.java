package com.example.Doctor_projects.model;

import java.util.List;

public class AvailableDayDTO {
    public String date;                 // 2025-12-31
    public List<AvailableSlotDTO> slots;
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}
	public List<AvailableSlotDTO> getSlots() {
		return slots;
	}
	public void setSlots(List<AvailableSlotDTO> slots) {
		this.slots = slots;
	}
	public AvailableDayDTO(String date, List<AvailableSlotDTO> slots) {
		super();
		this.date = date;
		this.slots = slots;
	}
	public AvailableDayDTO() {
		// TODO Auto-generated constructor stub
	}
    
}
