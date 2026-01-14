package com.example.Doctor_projects.model;

import java.util.List;

public class DoctorAvailabilityDTO {
    public String resourceId;
    public String doctorName;
    public boolean isFree;
    public List<AvailableSlotDTO> slots;
	public String getResourceId() {
		return resourceId;
	}
	public void setResourceId(String resourceId) {
		this.resourceId = resourceId;
	}
	public String getDoctorName() {
		return doctorName;
	}
	public void setDoctorName(String doctorName) {
		this.doctorName = doctorName;
	}
	public boolean isFree() {
		return isFree;
	}
	public void setFree(boolean isFree) {
		this.isFree = isFree;
	}
	public List<AvailableSlotDTO> getSlots() {
		return slots;
	}
	public void setSlots(List<AvailableSlotDTO> slots) {
		this.slots = slots;
	}
	public DoctorAvailabilityDTO(String resourceId, String doctorName, boolean isFree, List<AvailableSlotDTO> slots) {
		super();
		this.resourceId = resourceId;
		this.doctorName = doctorName;
		this.isFree = isFree;
		this.slots = slots;
	}
	public DoctorAvailabilityDTO() {
		// TODO Auto-generated constructor stub
	}
    
}
